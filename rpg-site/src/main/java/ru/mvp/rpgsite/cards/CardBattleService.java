package ru.mvp.rpgsite.cards;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.UserAccount;
import ru.mvp.rpgsite.user.UserAccountRepository;

@Service
public class CardBattleService {

    private final CardBattleRepository battles;
    private final CardGameService game;
    private final CardSkillRepository skills;
    private final CardRaceMatchupRepository matchups;
    private final PlayerCardRepository playerCards;
    private final PlayerCardRatingRepository ratings;
    private final CardCatalogRepository catalog;
    private final CardRewardRepository rewards;
    private final CardBattleChatRepository chats;
    private final CardImageStorage images;
    private final UserAccountRepository users;
    private final TrainingOpponent training;
    private final SpellService spells;
    private final ObjectMapper mapper;
    private final Random random = new Random();

    public CardBattleService(
            CardBattleRepository battles,
            CardGameService game,
            CardSkillRepository skills,
            CardRaceMatchupRepository matchups,
            PlayerCardRepository playerCards,
            PlayerCardRatingRepository ratings,
            CardCatalogRepository catalog,
            CardRewardRepository rewards,
            CardBattleChatRepository chats,
            CardImageStorage images,
            UserAccountRepository users,
            TrainingOpponent training,
            SpellService spells,
            ObjectMapper mapper
    ) {
        this.battles = battles;
        this.game = game;
        this.skills = skills;
        this.matchups = matchups;
        this.playerCards = playerCards;
        this.ratings = ratings;
        this.catalog = catalog;
        this.rewards = rewards;
        this.chats = chats;
        this.images = images;
        this.users = users;
        this.training = training;
        this.spells = spells;
        this.mapper = mapper.copy()
                .setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
                .setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE)
                .setVisibility(PropertyAccessor.IS_GETTER, JsonAutoDetect.Visibility.NONE);
    }

    @Transactional
    public CardBattle start(Long player1Id, Long player2Id) {
        return start(player1Id, player2Id, false);
    }

    @Transactional
    public CardBattle startPractice(Long playerId, Long botId) {
        return start(playerId, botId, true);
    }

    private CardBattle start(Long player1Id, Long player2Id, boolean practice) {
        CardBattle battle = new CardBattle();
        battle.setPublicId(UUID.randomUUID().toString());
        battle.setPlayer1Id(player1Id);
        battle.setPlayer2Id(player2Id);
        battle.setPractice(practice);
        battle.setStatus("ACTIVE");
        battle.setTurnUserId(player1Id);
        battle.setTurnStartedAt(Instant.now());
        BattleState state = new BattleState();
        state.p1 = buildSide(player1Id);
        state.p2 = buildSide(player2Id);
        gainTurnMana(state.p1, state);
        drawSpell(state.p1, state);
        if (practice) {
            state.log.add("Тренировочный бой против " + state.p2.username + ". Рейтинг и награды не меняются.");
        }
        state.phase = "DECLARE";
        state.attackerUserId = player1Id;
        state.log.add("Бой начался. Первым заявляет действие " + state.p1.username + ".");
        battle.setStateJson(write(state));
        return battles.save(battle);
    }

    @Transactional(readOnly = true)
    public CardBattle requireBattle(UserAccount user, String publicId) {
        CardBattle battle = battles.findByPublicId(publicId)
                .orElseThrow(() -> new BusinessException("Бой не найден."));
        if (!battle.getPlayer1Id().equals(user.getId()) && !battle.getPlayer2Id().equals(user.getId())) {
            throw new BusinessException("Это чужой бой.");
        }
        return battle;
    }

    @Transactional
    public CardBattle sync(UserAccount user, String publicId) {
        CardBattle battle = lockBattle(user, publicId);
        if (battle.getStateJson() != null
                && (!battle.getStateJson().contains("\"hero\":") || !battle.getStateJson().contains("\"spellHand\""))) {
            BattleState state = read(battle);
            battle.setStateJson(write(state));
            battles.save(battle);
        }
        expireIfNeeded(battle);
        playPracticeAi(battle);
        return battle;
    }

    public BattleState read(CardBattle battle) {
        try {
            BattleState state = mapper.readValue(battle.getStateJson(), BattleState.class);
            boolean legacy = battle.getStateJson() == null || !battle.getStateJson().contains("\"hero\":");
            boolean missingSpells = battle.getStateJson() == null || !battle.getStateJson().contains("\"spellHand\"");
            migrateCardMana(state.p1, legacy);
            migrateCardMana(state.p2, legacy);
            bringDeckToTable(state.p1);
            bringDeckToTable(state.p2);
            restoreHero(state.p1);
            restoreHero(state.p2);
            restoreSpells(state.p1, missingSpells);
            restoreSpells(state.p2, missingSpells);
            if (state.events == null) {
                state.events = new ArrayList<>();
            }
            if (state.log == null) {
                state.log = new ArrayList<>();
            }
            if (state.phase == null || state.phase.isBlank()) {
                state.phase = "DECLARE";
            }
            if (state.attackerUserId == null) {
                state.attackerUserId = battle.getTurnUserId();
            }
            restoreRows(state.p1);
            restoreRows(state.p2);
            if ("DECLARE".equals(state.phase)) {
                clearSideGuards(state.p1);
                clearSideGuards(state.p2);
            }
            enrich(state.p1);
            enrich(state.p2);
            return state;
        } catch (JsonProcessingException ex) {
            throw new BusinessException("Не удалось прочитать состояние боя.");
        }
    }

    @Transactional
    public CardBattle act(
            UserAccount user,
            String publicId,
            int actorSlot,
            String action,
            int skillSlot,
            String targetSide,
            int targetSlot
    ) {
        CardBattle battle = lockBattle(user, publicId);
        expireIfNeeded(battle);
        if (!"ACTIVE".equals(battle.getStatus())) {
            throw new BusinessException("Бой уже закончен.");
        }
        if (!battle.getTurnUserId().equals(user.getId())) {
            throw new BusinessException("Сейчас ход соперника.");
        }
        BattleState state = read(battle);
        requirePhase(state, "DECLARE");
        BattleState.Side me = state.sideOf(user.getId());
        BattleState.Side enemy = state.opponentOf(user.getId());
        BattleState.Fighter actor = me.boardCard(actorSlot);
        if (actor == null || actor.hp <= 0) {
            throw new BusinessException("Выберите живую свою карту на столе.");
        }
        BattleState.SkillView skill = skillOf(actor, skillSlot, action);
        int cost = skill.manaCost > 0 ? skill.manaCost : CardRules.manaCost(skill.slot, skill.skillType);
        if (actor.mana < cost) {
            throw new BusinessException("Не хватает манны. Нужно " + cost + ", есть " + actor.mana + ".");
        }
        boolean hostile = !"HEAL".equals(action);
        if ("HEAL".equals(action)) {
            if (!"ALLY".equals(targetSide)) {
                throw new BusinessException("Лечение применяется к своей карте.");
            }
            BattleState.Fighter target = me.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую союзную цель.");
            }
        } else {
            if (!"ENEMY".equals(targetSide)) {
                throw new BusinessException("Враждебное действие направлено на карту соперника.");
            }
            BattleState.Fighter target = enemy.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую вражескую цель.");
            }
            if ("ATTACK".equals(action)) {
                requireReach(actor, enemy, target, false);
            }
            if ("CURSE".equals(action) && CardRules.holdsMind(target.endurance)) {
                throw new BusinessException(target.name + " держит броню. Сначала снимите броню, потом действуйте на разум.");
            }
        }
        if ("HEAL".equals(action)) {
            BattleState.PendingAction heal = new BattleState.PendingAction();
            heal.actorUserId = user.getId();
            heal.actorSlot = actorSlot;
            heal.action = action;
            heal.skillSlot = skill.slot;
            heal.targetSide = targetSide;
            heal.targetSlot = targetSlot;
            heal.hostile = false;
            resolveSkillAt(state, heal, actor, me.boardCard(targetSlot), false);
            state.pending = null;
            if (!finishIfNeeded(battle, state, user.getId())) {
                beginDeclare(battle, state, enemy.userId);
            }
            battle.setStateJson(write(state));
            CardBattle healed = battles.save(battle);
            playPracticeAi(healed);
            return healed;
        }
        BattleState.PendingAction pending = new BattleState.PendingAction();
        pending.actorUserId = user.getId();
        pending.actorSlot = actorSlot;
        pending.action = action;
        pending.skillSlot = skill.slot;
        pending.targetSide = targetSide;
        pending.targetSlot = targetSlot;
        pending.hostile = hostile;
        state.pending = pending;
        state.phase = "DEFEND";
        state.formationUsed = false;
        BattleState.Fighter shown = "ALLY".equals(targetSide) ? me.boardCard(targetSlot) : enemy.boardCard(targetSlot);
        state.log.add(actor.name + " заявляет действие против " + (shown == null ? "цели" : shown.name)
                + ". Соперник видит цель, но не само действие.");
        battle.setTurnUserId(enemy.userId);
        battle.setTurnStartedAt(Instant.now());
        battle.setStateJson(write(state));
        CardBattle saved = battles.save(battle);
        playPracticeAi(saved);
        return saved;
    }

    @Transactional
    public CardBattle playSpell(UserAccount user, String publicId, int handIndex, String targetSide, int targetSlot) {
        CardBattle battle = lockBattle(user, publicId);
        expireIfNeeded(battle);
        if (!"ACTIVE".equals(battle.getStatus())) {
            throw new BusinessException("Бой уже закончен.");
        }
        if (!battle.getTurnUserId().equals(user.getId())) {
            throw new BusinessException("Сейчас ход соперника.");
        }
        BattleState state = read(battle);
        requirePhase(state, "DECLARE");
        BattleState.Side me = state.sideOf(user.getId());
        BattleState.Side enemy = state.opponentOf(user.getId());
        if (me.spellHand == null || handIndex < 0 || handIndex >= me.spellHand.size()) {
            throw new BusinessException("Выберите заклинание из руки.");
        }
        BattleState.SpellCard spell = me.spellHand.get(handIndex);
        BattleState.Fighter caster = spellCaster(me, spell.manaCost);
        if (caster == null) {
            throw new BusinessException("Нет живой карты, которая может заплатить манну за заклинание.");
        }
        boolean hostile = !"HEAL".equals(spell.spellType);
        if (!hostile) {
            if (!"ALLY".equals(targetSide)) {
                throw new BusinessException("Лечение применяется к своей карте.");
            }
            BattleState.Fighter target = me.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую союзную цель.");
            }
            resolveSpellAt(state, user.getId(), handIndex, targetSide, targetSlot, target);
            state.pending = null;
            if (!finishIfNeeded(battle, state, user.getId())) {
                beginDeclare(battle, state, enemy.userId);
            }
            battle.setStateJson(write(state));
            CardBattle healed = battles.save(battle);
            playPracticeAi(healed);
            return healed;
        } else {
            if (!"ENEMY".equals(targetSide)) {
                throw new BusinessException("Заклинание бьёт по карте соперника.");
            }
            BattleState.Fighter target = enemy.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую вражескую цель.");
            }
            if (CardRules.mindEffect(spell.spellType) && CardRules.holdsMind(target.endurance)) {
                throw new BusinessException(target.name + " держит броню. Сначала снимите броню, потом действуйте на разум.");
            }
        }
        BattleState.PendingAction pending = new BattleState.PendingAction();
        pending.actorUserId = user.getId();
        pending.actorSlot = slotOf(me, caster);
        pending.action = "SPELL";
        pending.spellHandIndex = handIndex;
        pending.targetSide = targetSide;
        pending.targetSlot = targetSlot;
        pending.hostile = hostile;
        state.pending = pending;
        state.phase = "DEFEND";
        state.formationUsed = false;
        BattleState.Fighter shown = "ALLY".equals(targetSide) ? me.boardCard(targetSlot) : enemy.boardCard(targetSlot);
        state.log.add(me.username + " заявляет заклинание против " + (shown == null ? "цели" : shown.name)
                + ". Соперник видит цель, но не само заклинание.");
        battle.setTurnUserId(enemy.userId);
        battle.setTurnStartedAt(Instant.now());
        battle.setStateJson(write(state));
        CardBattle saved = battles.save(battle);
        playPracticeAi(saved);
        return saved;
    }

    @Transactional
    public CardBattle defend(
            UserAccount user,
            String publicId,
            String action,
            int actorSlot,
            int skillSlot,
            Integer spellHandIndex,
            String targetSide,
            int targetSlot
    ) {
        CardBattle battle = lockBattle(user, publicId);
        expireIfNeeded(battle);
        if (!"ACTIVE".equals(battle.getStatus())) {
            throw new BusinessException("Бой уже закончен.");
        }
        if (!battle.getTurnUserId().equals(user.getId())) {
            throw new BusinessException("Сейчас отвечает соперник.");
        }
        BattleState state = read(battle);
        requirePhase(state, "DEFEND");
        applyDefense(state, user.getId(), action, actorSlot, skillSlot, spellHandIndex, targetSide, targetSlot);
        afterDefense(battle, state);
        battle.setStateJson(write(state));
        CardBattle saved = battles.save(battle);
        playPracticeAi(saved);
        return saved;
    }

    @Transactional
    public CardBattle roll(UserAccount user, String publicId) {
        CardBattle battle = lockBattle(user, publicId);
        expireIfNeeded(battle);
        if (!"ACTIVE".equals(battle.getStatus())) {
            throw new BusinessException("Бой уже закончен.");
        }
        if (!battle.getTurnUserId().equals(user.getId())) {
            throw new BusinessException("Сейчас бросает соперник.");
        }
        BattleState state = read(battle);
        requirePhase(state, "ROLL");
        applyRoll(battle, state, user.getId());
        battle.setStateJson(write(state));
        CardBattle saved = battles.save(battle);
        playPracticeAi(saved);
        return saved;
    }

    @Transactional
    public CardBattle rearrange(UserAccount user, String publicId, int slotA, int slotB) {
        CardBattle battle = lockBattle(user, publicId);
        expireIfNeeded(battle);
        if (!"ACTIVE".equals(battle.getStatus())) {
            throw new BusinessException("Бой уже закончен.");
        }
        if (!battle.getTurnUserId().equals(user.getId())) {
            throw new BusinessException("Сейчас ход соперника.");
        }
        BattleState state = read(battle);
        requirePhase(state, "DECLARE");
        if (state.formationUsed) {
            throw new BusinessException("Строй уже меняли в этой заявке.");
        }
        BattleState.Side me = state.sideOf(user.getId());
        BattleState.Fighter first = me.boardCard(slotA);
        BattleState.Fighter second = me.boardCard(slotB);
        if (first == null || second == null || first.hp <= 0 || second.hp <= 0) {
            throw new BusinessException("Выберите две живые свои карты.");
        }
        if (slotA == slotB) {
            first.row = "FRONT".equals(first.row) ? "BACK" : "FRONT";
            clearGuard(me, first);
            state.log.add(first.name + " переходит в " + ("FRONT".equals(first.row) ? "передний" : "задний") + " ряд.");
        } else {
            String row = first.row;
            first.row = second.row;
            second.row = row;
            me.board.set(slotA, second);
            me.board.set(slotB, first);
            clearGuard(me, first);
            clearGuard(me, second);
            state.log.add(me.username + " меняет строй: " + first.name + " и " + second.name + ".");
        }
        state.formationUsed = true;
        battle.setStateJson(write(state));
        return battles.save(battle);
    }

    @Transactional
    public CardBattle pursue(UserAccount user, String publicId, String choice) {
        CardBattle battle = lockBattle(user, publicId);
        expireIfNeeded(battle);
        if (!"ACTIVE".equals(battle.getStatus())) {
            return battle;
        }
        BattleState state = read(battle);
        requirePhase(state, "PURSUIT");
        if (!battle.getTurnUserId().equals(user.getId())) {
            throw new BusinessException("Решение о преследовании принимает соперник.");
        }
        Long fleer = state.surrenderedUserId;
        Long hunter = user.getId();
        if ("RELEASE".equals(choice)) {
            state.log.add(user.getUsername() + " отпускает соперника.");
            close(battle, state, hunter, false);
        } else if ("PURSUE".equals(choice)) {
            int hunterRoll = rollPair(state, user.getUsername());
            int fleerRoll = rollPair(state, game.username(fleer));
            int guard = 0;
            while (hunterRoll == fleerRoll && guard < 8) {
                state.log.add("Кубики преследования равны. Бросок повторяется.");
                hunterRoll = rollPair(state, user.getUsername());
                fleerRoll = rollPair(state, game.username(fleer));
                guard++;
            }
            Long winner = hunterRoll > fleerRoll ? hunter : fleer;
            state.log.add("Преследование: " + hunterRoll + " против " + fleerRoll + ".");
            close(battle, state, winner, false);
        } else {
            throw new BusinessException("Выберите: отпустить или преследовать.");
        }
        battle.setStateJson(write(state));
        return battles.save(battle);
    }

    @Transactional
    public CardBattle surrender(UserAccount user, String publicId) {
        CardBattle battle = lockBattle(user, publicId);
        expireIfNeeded(battle);
        if (!"ACTIVE".equals(battle.getStatus())) {
            return battle;
        }
        BattleState state = read(battle);
        if ("PURSUIT".equals(state.phase)) {
            return battle;
        }
        Long hunter = battle.getPlayer1Id().equals(user.getId()) ? battle.getPlayer2Id() : battle.getPlayer1Id();
        state.phase = "PURSUIT";
        state.pending = null;
        state.surrenderedUserId = user.getId();
        state.log.add(user.getUsername() + " сдаётся. Соперник решает: отпустить или преследовать.");
        battle.setTurnUserId(hunter);
        battle.setTurnStartedAt(Instant.now());
        battle.setStateJson(write(state));
        CardBattle saved = battles.save(battle);
        playPracticeAi(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public CardReward rewardOf(Long battleId) {
        return rewards.findByBattleId(battleId).orElse(null);
    }

    @Transactional(readOnly = true)
    public CardReward pendingDrop(Long userId) {
        CardReward reward = rewards.findFirstByUserIdAndPlayerCardIdIsNullOrderByIdDesc(userId).orElse(null);
        if (reward == null || !isPending(reward, offerIds(reward))) {
            return rewards.findByUserIdOrderByIdDesc(userId).stream()
                    .filter(item -> isPending(item, offerIds(item)))
                    .findFirst()
                    .orElse(null);
        }
        return reward;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dropView(UserAccount user, CardBattle battle) {
        CardReward reward = rewardOf(battle.getId());
        if (reward == null || !reward.getUserId().equals(user.getId())) {
            return null;
        }
        Map<String, Object> drop = new LinkedHashMap<>();
        List<Long> offerIds = offerIds(reward);
        boolean pending = isPending(reward, offerIds);
        drop.put("pending", pending);
        drop.put("chosenSlot", pending ? null : chosenSlot(reward, offerIds));
        List<Map<String, Object>> offers = new ArrayList<>();
        if (offerIds.isEmpty() && reward.getCatalogId() != null) {
            offers.add(revealedOffer(0, game.requireCatalog(reward.getCatalogId())));
        } else {
            for (int slot = 0; slot < offerIds.size(); slot++) {
                if (!pending && reward.getChosenSlot() != null && reward.getChosenSlot() == slot) {
                    offers.add(revealedOffer(slot, game.requireCatalog(offerIds.get(slot))));
                } else if (!pending && reward.getCatalogId() != null && reward.getCatalogId().equals(offerIds.get(slot))) {
                    offers.add(revealedOffer(slot, game.requireCatalog(offerIds.get(slot))));
                } else {
                    Map<String, Object> hidden = new LinkedHashMap<>();
                    hidden.put("slot", slot);
                    hidden.put("revealed", false);
                    offers.add(hidden);
                }
            }
        }
        drop.put("offers", offers);
        boolean duplicate = !pending
                && reward.getCatalogId() != null
                && game.ownsCatalog(user.getId(), reward.getCatalogId())
                && reward.getPlayerCardId() != null;
        drop.put("duplicate", duplicate);
        drop.put("canConvert", duplicate && canConvert(reward.getPlayerCardId()));
        drop.put("convertXp", CardRules.DUPLICATE_XP);
        return drop;
    }

    @Transactional
    public Map<String, Object> pickDrop(UserAccount user, String publicId, int slot) {
        CardBattle battle = lockBattle(user, publicId);
        if (!"FINISHED".equals(battle.getStatus())) {
            throw new BusinessException("Сначала закончите бой.");
        }
        CardReward reward = rewards.findByBattleId(battle.getId())
                .orElseThrow(() -> new BusinessException("В этом бою нет выпадения карты."));
        if (!reward.getUserId().equals(user.getId())) {
            throw new BusinessException("Карту выбирает победитель.");
        }
        List<Long> offerIds = offerIds(reward);
        if (!isPending(reward, offerIds)) {
            return dropView(user, battle);
        }
        if (slot < 0 || slot >= offerIds.size()) {
            throw new BusinessException("Выберите одну из трёх карт.");
        }
        CardCatalog chosen = game.requireCatalog(offerIds.get(slot));
        boolean duplicate = game.ownsCatalog(user.getId(), chosen.getId());
        PlayerCard owned = game.grantCard(user.getId(), chosen);
        reward.setChosenSlot(slot);
        reward.setCatalogId(chosen.getId());
        reward.setPlayerCardId(owned.getId());
        rewards.save(reward);
        BattleState state = read(battle);
        state.log.add("Победитель берёт карту: " + chosen.getName()
                + " · " + CardRules.raceName(chosen.getRaceCode())
                + " · " + CardRules.rarityLabel(chosen.getRarity()) + ".");
        if (duplicate) {
            state.log.add("Такая карта уже есть. Копию можно преобразовать в " + CardRules.DUPLICATE_XP + " опыта.");
        }
        battle.setStateJson(write(state));
        battles.save(battle);
        return dropView(user, battle);
    }

    @Transactional
    public Map<String, Object> convertDrop(UserAccount user, String publicId) {
        CardBattle battle = lockBattle(user, publicId);
        CardReward reward = rewards.findByBattleId(battle.getId())
                .orElseThrow(() -> new BusinessException("В этом бою нет выпадения карты."));
        if (!reward.getUserId().equals(user.getId())) {
            throw new BusinessException("Карту выбирает победитель.");
        }
        if (reward.getPlayerCardId() == null) {
            throw new BusinessException("Сначала выберите карту.");
        }
        game.convertCopy(user, reward.getPlayerCardId());
        BattleState state = read(battle);
        state.log.add("Лишняя копия преобразована в " + CardRules.DUPLICATE_XP + " опыта.");
        battle.setStateJson(write(state));
        battles.save(battle);
        return dropView(user, battle);
    }

    private boolean canConvert(Long playerCardId) {
        return playerCards.findById(playerCardId)
                .map(card -> card.getCopies() > 1)
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public List<CardBattleChat> chatOf(Long battleId) {
        return chats.findTop80ByBattleIdOrderByIdAsc(battleId);
    }

    @Transactional
    public CardBattleChat say(UserAccount user, String publicId, String raw) {
        CardBattle battle = requireBattle(user, publicId);
        String body = raw == null ? "" : raw.trim().replaceAll("\\s+", " ");
        if (body.isEmpty()) {
            throw new BusinessException("Напишите сообщение.");
        }
        if (body.length() > 200) {
            throw new BusinessException("Сообщение длиннее 200 знаков.");
        }
        CardBattleChat message = new CardBattleChat();
        message.setBattleId(battle.getId());
        message.setUserId(user.getId());
        message.setUsername(user.getUsername());
        message.setBody(body);
        return chats.save(message);
    }

    public long remainingMs(CardBattle battle) {
        if (!"ACTIVE".equals(battle.getStatus()) || battle.getTurnStartedAt() == null) {
            return 0;
        }
        long elapsed = Instant.now().toEpochMilli() - battle.getTurnStartedAt().toEpochMilli();
        return Math.max(0, CardRules.TURN_SECONDS * 1000L - elapsed);
    }

    private CardBattle lockBattle(UserAccount user, String publicId) {
        CardBattle battle = battles.findByPublicIdForUpdate(publicId)
                .orElseThrow(() -> new BusinessException("Бой не найден."));
        if (!battle.getPlayer1Id().equals(user.getId()) && !battle.getPlayer2Id().equals(user.getId())) {
            throw new BusinessException("Это чужой бой.");
        }
        return battle;
    }

    private void expireIfNeeded(CardBattle battle) {
        if (!"ACTIVE".equals(battle.getStatus())) {
            return;
        }
        Instant started = battle.getTurnStartedAt() == null ? battle.getCreatedAt() : battle.getTurnStartedAt();
        if (started.plusSeconds(CardRules.TURN_SECONDS).isAfter(Instant.now())) {
            return;
        }
        BattleState state = read(battle);
        String username = game.username(battle.getTurnUserId());
        if ("PURSUIT".equals(state.phase)) {
            state.log.add(username + " не решил вопрос преследования. Соперник отпущен.");
            close(battle, state, battle.getTurnUserId(), false);
        } else if ("DEFEND".equals(state.phase)) {
            state.log.add(username + " не успел ответить. Защита пропущена.");
            applyDefense(state, battle.getTurnUserId(), "SKIP", 0, 0, null, "ALLY", 0);
            afterDefense(battle, state);
        } else if ("ROLL".equals(state.phase)) {
            state.log.add(username + " не успел бросить кубики. Бросок выполнен.");
            autoRoll(battle, state);
        } else {
            state.log.add(username + " не успел заявить действие за 2 минуты. Заявка переходит сопернику.");
            Long next = battle.getTurnUserId().equals(battle.getPlayer1Id()) ? battle.getPlayer2Id() : battle.getPlayer1Id();
            beginDeclare(battle, state, next);
        }
        battle.setStateJson(write(state));
        battles.save(battle);
        playPracticeAi(battle);
    }

    private void passTurn(CardBattle battle, BattleState state, Long next) {
        beginDeclare(battle, state, next);
    }

    private void beginDeclare(CardBattle battle, BattleState state, Long next) {
        clearSideGuards(state.p1);
        clearSideGuards(state.p2);
        battle.setTurnUserId(next);
        battle.setTurnStartedAt(Instant.now());
        state.phase = "DECLARE";
        state.attackerUserId = next;
        state.pending = null;
        state.formationUsed = false;
        state.round += 1;
        gainTurnMana(state.sideOf(next), state);
        tickCurses(state.sideOf(next), state);
        drawSpell(state.sideOf(next), state);
        bringDeckToTable(state.p1);
        bringDeckToTable(state.p2);
        finishIfNeeded(battle, state, next);
    }

    private boolean finishIfNeeded(CardBattle battle, BattleState state, Long actingUserId) {
        boolean p1dead = state.p1.empty();
        boolean p2dead = state.p2.empty();
        if (!p1dead && !p2dead) {
            return false;
        }
        if (p1dead && p2dead) {
            close(battle, state, null, true);
            return true;
        }
        close(battle, state, p1dead ? state.p2.userId : state.p1.userId, false);
        return true;
    }

    private void close(CardBattle battle, BattleState state, Long winnerId, boolean draw) {
        battle.setStatus("FINISHED");
        battle.setFinishedAt(Instant.now());
        battle.setWinnerId(winnerId);
        clearSideGuards(state.p1);
        clearSideGuards(state.p2);
        buryFallen(state, state.p1, battle.isPractice());
        buryFallen(state, state.p2, battle.isPractice());
        if (battle.isPractice()) {
            state.log.add("Тренировочный бой окончен. Рейтинг, награды и очки героя не меняются.");
            return;
        }
        PlayerCardRating r1 = game.ensureRating(battle.getPlayer1Id());
        PlayerCardRating r2 = game.ensureRating(battle.getPlayer2Id());
        if (draw) {
            r1.setDraws(r1.getDraws() + 1);
            r2.setDraws(r2.getDraws() + 1);
            state.log.add("Ничья. Рейтинг не изменился.");
        } else {
            PlayerCardRating winner = winnerId.equals(r1.getUserId()) ? r1 : r2;
            PlayerCardRating loser = winner == r1 ? r2 : r1;
            winner.setRating(winner.getRating() + 20);
            winner.setWins(winner.getWins() + 1);
            loser.setRating(Math.max(0, loser.getRating() - 12));
            loser.setLosses(loser.getLosses() + 1);
            grantWinCards(state, winner.getUserId());
            game.grantHeroPoint(winner.getUserId());
            state.log.add("Победитель получает 1 очко героя.");
            List<CardCatalog> offers = rollDropOffers();
            CardReward reward = new CardReward();
            reward.setBattleId(battle.getId());
            reward.setUserId(winner.getUserId());
            reward.setOfferCatalogIds(offers.stream().map(card -> String.valueOf(card.getId())).reduce((a, b) -> a + "," + b).orElse(""));
            rewards.save(reward);
            state.log.add("Победитель выбирает одну из трёх закрытых карт.");
        }
        ratings.save(r1);
        ratings.save(r2);
    }

    private void grantWinCards(BattleState state, Long userId) {
        BattleState.Side side = state.p1.userId.equals(userId) ? state.p1 : state.p2;
        int gained = 0;
        for (BattleState.Fighter fighter : side.board) {
            if (fighter.playerCardId == null) {
                continue;
            }
            game.addBattleExperience(fighter.playerCardId, CardRules.WIN_XP);
            gained++;
        }
        if (gained > 0) {
            state.log.add("Карты победителя в бою получают по " + CardRules.WIN_XP + " опыта.");
        }
    }

    private List<CardCatalog> rollDropOffers() {
        Set<Long> used = new LinkedHashSet<>();
        List<CardCatalog> offers = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            CardCatalog card = rollDrop();
            int guard = 0;
            while (used.contains(card.getId()) && guard < 24) {
                card = rollDrop();
                guard++;
            }
            used.add(card.getId());
            offers.add(card);
        }
        return offers;
    }

    private CardCatalog rollDrop() {
        List<CardCatalog> enabled = catalog.findByActiveTrueAndDropEnabledTrue();
        if (enabled.isEmpty()) {
            throw new BusinessException("Пул выпадения пуст. Включите галочку выпадения у карт в админке.");
        }
        String rarity = CardRules.rollRarity(random);
        List<CardCatalog> pool = enabled.stream()
                .filter(card -> rarity.equals(card.getRarity()))
                .toList();
        if (pool.isEmpty()) {
            pool = enabled;
        }
        // Пул не зависит от расы главного героя: после боя может выпасть персонаж любой расы.
        return pool.get(random.nextInt(pool.size()));
    }

    private boolean isPending(CardReward reward, List<Long> offerIds) {
        return reward.getPlayerCardId() == null
                && reward.getChosenSlot() == null
                && offerIds != null
                && !offerIds.isEmpty();
    }

    private List<Long> offerIds(CardReward reward) {
        List<Long> ids = new ArrayList<>();
        if (reward.getOfferCatalogIds() == null || reward.getOfferCatalogIds().isBlank()) {
            return ids;
        }
        for (String part : reward.getOfferCatalogIds().split(",")) {
            if (!part.isBlank()) {
                ids.add(Long.parseLong(part.trim()));
            }
        }
        return ids;
    }

    private int chosenSlot(CardReward reward, List<Long> offerIds) {
        if (reward.getChosenSlot() != null) {
            return reward.getChosenSlot();
        }
        if (reward.getCatalogId() != null) {
            int index = offerIds.indexOf(reward.getCatalogId());
            return Math.max(index, 0);
        }
        return 0;
    }

    private Map<String, Object> revealedOffer(int slot, CardCatalog card) {
        Map<String, Object> offer = new LinkedHashMap<>();
        offer.put("slot", slot);
        offer.put("revealed", true);
        offer.put("name", card.getName());
        offer.put("raceCode", card.getRaceCode());
        offer.put("raceName", CardRules.raceName(card.getRaceCode()));
        offer.put("rarity", card.getRarity());
        offer.put("rarityLabel", CardRules.rarityLabel(card.getRarity()));
        offer.put("description", card.getDescription());
        offer.put("imageUrl", images.displayUrl(card.getImageFile()));
        return offer;
    }

    private BattleState.Side buildSide(Long userId) {
        BattleState.Side side = new BattleState.Side();
        side.userId = userId;
        side.username = game.username(userId);
        List<CardGameService.CardView> deck = game.deck(userId);
        if (deck.size() != CardRules.DECK_SIZE) {
            throw new BusinessException("У игрока " + side.username + " нет сохранённой колоды из 5 карт.");
        }
        spells.ensureLoadout(userId);
        if (spells.deck(userId).size() > CardRules.SPELL_DECK_SIZE) {
            throw new BusinessException("У игрока " + side.username + " в колоде больше 10 заклинаний.");
        }
        side.heroCardId = deck.get(0).playerCardId();
        List<BattleState.Fighter> all = new ArrayList<>();
        for (CardGameService.CardView card : deck) {
            all.add(fighter(card));
        }
        CardCombo.Result combo = CardCombo.apply(all);
        side.comboNotes = new ArrayList<>(combo.lines());
        attachHero(all.get(0), userId);
        all.forEach(this::enrichSideFighter);
        side.board.addAll(all);
        side.rowsReady = true;
        dealSpells(side, userId);
        return side;
    }

    private void bringDeckToTable(BattleState.Side side) {
        if (side == null) {
            return;
        }
        if (side.board == null) {
            side.board = new ArrayList<>();
        }
        if (side.reserve != null && !side.reserve.isEmpty()) {
            side.board.addAll(side.reserve);
            side.reserve.clear();
        }
        if (side.fallen != null && !side.fallen.isEmpty()) {
            side.board.addAll(side.fallen);
            side.fallen.clear();
        }
    }

    private void attachHero(BattleState.Fighter fighter, Long userId) {
        fighter.hero = true;
        PlayerCard card = fighter.playerCardId == null ? null : playerCards.findById(fighter.playerCardId).orElse(null);
        String heroCode = fighter.heroCode;
        if (card != null) {
            fighter.bladeRank = card.getHeroBladeRank();
            fighter.wardRank = card.getHeroWardRank();
            fighter.willRank = card.getHeroWillRank();
            heroCode = catalog.findById(card.getCatalogId()).map(CardCatalog::getCode).orElse(heroCode);
        } else if (userId != null) {
            game.ensureHero(userId);
        }
        fighter.heroCode = heroCode;
        fighter.skills.removeIf(skill -> skill.slot >= HeroTree.BLADE_SLOT);
        addHeroSkill(fighter, "BLADE", fighter.bladeRank);
        addHeroSkill(fighter, "WARD", fighter.wardRank);
        addHeroSkill(fighter, "WILL", fighter.willRank);
        enrichSideFighter(fighter);
    }

    private void addHeroSkill(BattleState.Fighter fighter, String branch, int rank) {
        HeroTree.SkillSpec spec = HeroTree.activeSkill(fighter.heroCode, branch, rank);
        if (spec == null) {
            return;
        }
        BattleState.SkillView view = new BattleState.SkillView();
        view.slot = HeroTree.slotOf(branch);
        view.name = spec.name();
        view.skillType = spec.skillType();
        view.effectKind = spec.effectKind();
        view.power = spec.power();
        view.durationTurns = spec.duration();
        view.manaCost = spec.manaCost();
        view.description = spec.name();
        fighter.skills.add(view);
    }

    private BattleState.Fighter fighter(CardGameService.CardView card) {
        BattleState.Fighter fighter = new BattleState.Fighter();
        fighter.playerCardId = card.playerCardId();
        fighter.catalogId = card.catalogId();
        fighter.name = card.name();
        fighter.raceCode = card.raceCode();
        fighter.raceName = card.raceName();
        fighter.classCode = card.classCode();
        fighter.className = card.className();
        fighter.rarity = card.rarity();
        fighter.description = card.description();
        fighter.stars = card.stars();
        fighter.strength = card.strength();
        fighter.intellect = card.intellect();
        fighter.damage = card.damage();
        fighter.hp = card.durability();
        fighter.maxHp = card.durability();
        fighter.speed = card.speed();
        fighter.endurance = card.endurance();
        fighter.maxEndurance = card.endurance();
        fighter.mana = card.startMana();
        fighter.maxMana = CardRules.MAX_MANA;
        fighter.imageUrl = card.imageUrl();
        fighter.heroCode = card.code();
        fighter.row = "LINE";
        for (CardGameService.SkillLine skill : card.skills()) {
            if (!skill.open()) {
                continue;
            }
            BattleState.SkillView view = new BattleState.SkillView();
            view.slot = skill.slot();
            view.name = skill.name();
            view.skillType = skill.skillType();
            view.effectKind = skill.effectKind();
            view.power = skill.power();
            view.durationTurns = skill.durationTurns();
            view.manaCost = skill.manaCost();
            view.description = skill.description();
            view.effect = skill.effect();
            fighter.skills.add(view);
        }
        enrichSideFighter(fighter);
        return fighter;
    }

    private void enrich(BattleState.Side side) {
        if (side == null) {
            return;
        }
        side.all().forEach(this::enrichSideFighter);
        attachSpellArt(side.spellHand);
        attachSpellArt(side.spellDeck);
    }

    private void migrateCardMana(BattleState.Side side, boolean legacy) {
        if (side == null) {
            return;
        }
        boolean missing = legacy || side.all().stream().anyMatch(fighter -> fighter.maxMana <= 0);
        if (!missing) {
            return;
        }
        int shared = side.mana > 0 ? side.mana : CardRules.START_MANA;
        for (BattleState.Fighter fighter : side.all()) {
            fighter.maxMana = CardRules.MAX_MANA;
            if (legacy || fighter.mana <= 0) {
                fighter.mana = Math.min(CardRules.MAX_MANA, shared);
            }
        }
    }

    private void restoreHero(BattleState.Side side) {
        if (side == null || side.userId == null || side.heroCardId == null) {
            return;
        }
        BattleState.Fighter hero = side.hero();
        if (hero == null) {
            return;
        }
        hero.skills.removeIf(skill -> skill.slot >= HeroTree.BLADE_SLOT);
        attachHero(hero, side.userId);
    }

    private void gainTurnMana(BattleState.Side side, BattleState state) {
        for (BattleState.Fighter fighter : side.all()) {
            if (fighter.hp <= 0) {
                continue;
            }
            int gain = CardRules.turnManaGain(fighter.speed)
                    + (fighter.hero ? HeroTree.manaBonus(fighter.heroCode, fighter.willRank) : 0);
            int before = fighter.mana;
            fighter.mana = CardRules.gainMana(fighter.mana, gain);
            if (fighter.mana != before) {
                state.log.add(fighter.name + " получает " + (fighter.mana - before)
                        + " манны. Сейчас " + fighter.mana + "/" + fighter.maxMana + ".");
                pushEvent(state, "MANA", side, fighter, slotOf(side, fighter), side, fighter, slotOf(side, fighter),
                        0, null, null, fighter.mana - before, false, false, false, "idle");
            }
        }
    }

    private void attachImage(BattleState.Fighter fighter) {
        if (fighter == null || fighter.catalogId == null) {
            return;
        }
        catalog.findById(fighter.catalogId).ifPresent(card -> {
            String file = card.getImageFile();
            if (file == null || file.isBlank()) {
                return;
            }
            fighter.imageUrl = images.displayUrl(file);
            fighter.woundedImageUrl = images.displayUrl(images.variantFile(file, "wounded"));
            fighter.deadImageUrl = images.displayUrl(images.variantFile(file, "dead"));
            if (fighter.heroCode == null || fighter.heroCode.isBlank()) {
                fighter.heroCode = card.getCode();
            }
            if (fighter.raceCode == null || fighter.raceCode.isBlank()) {
                fighter.raceCode = card.getRaceCode();
            }
        });
        fighter.idleSpriteUrl = images.originalUrl(images.battleSpriteFile(fighter.raceCode, fighter.heroCode, "idle"));
        fighter.attackSpriteUrl = images.originalUrl(images.battleSpriteFile(fighter.raceCode, fighter.heroCode, "attack"));
        fighter.castSpriteUrl = images.originalUrl(images.battleSpriteFile(fighter.raceCode, fighter.heroCode, "cast"));
    }

    private void enrichSideFighter(BattleState.Fighter fighter) {
        if (fighter == null) {
            return;
        }
        CardRules.CardClass cardClass = CardRules.cardClass(fighter.classCode);
        if (fighter.speed <= 0) {
            fighter.speed = cardClass.speed();
        }
        if (fighter.maxEndurance <= 0 && fighter.endurance > 0) {
            fighter.maxEndurance = fighter.endurance;
        } else if (fighter.maxEndurance <= 0 && fighter.endurance <= 0 && cardClass.endurance() > 0
                && fighter.hp == fighter.maxHp && (fighter.curses == null || fighter.curses.isEmpty())) {
            fighter.endurance = cardClass.endurance();
            fighter.maxEndurance = fighter.endurance;
        }
        fighter.accuracy = CardRules.accuracy(fighter.intellect, cardClass.accuracy(), fighter.speed);
        fighter.missChance = CardRules.missChance(fighter.intellect, cardClass.accuracy(), fighter.speed);
        if (fighter.maxMana <= 0) {
            fighter.maxMana = CardRules.MAX_MANA;
        }
        if (fighter.mana < 0) {
            fighter.mana = 0;
        }
        attachImage(fighter);
        int attackPower = fighter.skills.stream()
                .filter(skill -> "ATTACK".equals(skill.skillType))
                .mapToInt(skill -> skill.power)
                .findFirst()
                .orElse(0);
        int weaken = fighter.curses.stream()
                .filter(curse -> "WEAKEN".equals(curse.kind))
                .mapToInt(curse -> curse.power)
                .sum();
        int bladeBonus = fighter.hero ? HeroTree.hitBonus(fighter.heroCode, fighter.bladeRank) : 0;
        int[] range = CardRules.damageRange(
                fighter.strength, fighter.intellect, fighter.damage, attackPower + bladeBonus, weaken, 1.0);
        fighter.attackMin = range[0];
        fighter.attackMax = range[1];
        List<String> preyRaces = advantageRaces(fighter.raceCode);
        List<String> toughRaces = threatenedBy(fighter.raceCode);
        fighter.preyRaces = preyRaces;
        fighter.toughRaces = toughRaces;
        for (BattleState.SkillView skill : fighter.skills) {
            skill.manaCost = CardRules.skillManaCost(skill.skillType, skill.slot, skill.power, skill.manaCost);
            if (skill.effectKind == null || skill.effectKind.isBlank()) {
                skill.effectKind = CardRules.effectKind(skill.skillType, skill.slot);
            }
            skill.effect = CardRules.skillEffect(
                    skill.skillType,
                    skill.effectKind,
                    skill.power + ("ATTACK".equals(skill.skillType) ? bladeBonus : 0),
                    skill.durationTurns,
                    fighter.strength,
                    fighter.intellect,
                    fighter.damage,
                    skill.manaCost,
                    preyRaces,
                    toughRaces
            );
            skill.imageUrl = images.displayUrl(images.skillArtFile(
                    fighter.raceCode,
                    fighter.heroCode,
                    skill.slot,
                    fighter.bladeRank,
                    fighter.wardRank,
                    fighter.willRank
            ));
        }
    }

    private BattleState.SkillView skillOf(BattleState.Fighter actor, int skillSlot, String action) {
        for (BattleState.SkillView skill : actor.skills) {
            if (skill.slot == skillSlot && skill.skillType.equals(action)) {
                return skill;
            }
        }
        throw new BusinessException("Этот навык сейчас недоступен.");
    }

    private String curseKind(BattleState.SkillView skill) {
        if (skill.effectKind != null && !skill.effectKind.isBlank()) {
            return "DOT".equals(skill.effectKind) ? "DOT" : "WEAKEN";
        }
        return skill.slot == 5 ? "DOT" : "WEAKEN";
    }

    private List<String> advantageRaces(String attacker) {
        List<String> races = new ArrayList<>();
        for (CardRaceMatchup row : matchups.findByAttackerCode(attacker)) {
            if (row.getDiceBonus() > 0) {
                races.add(row.getDefenderCode());
            }
        }
        races.sort(Comparator.comparingInt(CardRules::raceOrder));
        return races;
    }

    private List<String> threatenedBy(String defender) {
        List<String> races = new ArrayList<>();
        for (CardRaceMatchup row : matchups.findByDefenderCode(defender)) {
            if (row.getDiceBonus() > 0) {
                races.add(row.getAttackerCode());
            }
        }
        races.sort(Comparator.comparingInt(CardRules::raceOrder));
        return races;
    }

    private int raceDiceBonus(BattleState.Fighter actor, BattleState.Fighter target) {
        if (actor == null || target == null || actor.raceCode == null || target.raceCode == null) {
            return 0;
        }
        return matchups.findByAttackerCodeAndDefenderCode(actor.raceCode, target.raceCode)
                .map(CardRaceMatchup::getDiceBonus)
                .orElse(0);
    }

    private int hit(BattleState.Fighter actor, BattleState.Fighter target, int skillPower) {
        int weaken = actor.curses.stream()
                .filter(curse -> "WEAKEN".equals(curse.kind))
                .mapToInt(curse -> curse.power)
                .sum();
        int bonus = actor.hero ? HeroTree.hitBonus(actor.heroCode, actor.bladeRank) : 0;
        int[] range = CardRules.damageRange(
                actor.strength, actor.intellect, actor.damage, skillPower + bonus, weaken, 1.0);
        return range[0] + random.nextInt(range[1] - range[0] + 1);
    }

    private void tickCurses(BattleState.Side side, BattleState state) {
        for (BattleState.Fighter fighter : side.board) {
            List<BattleState.Curse> left = new ArrayList<>();
            for (BattleState.Curse curse : fighter.curses) {
                if ("DOT".equals(curse.kind) && fighter.hp > 0) {
                    if (CardRules.holdsMind(fighter.endurance)) {
                        state.log.add(fighter.name + " держит броню, «" + curse.name + "» не действует.");
                    } else {
                        int tick = Math.max(0, curse.power);
                        fighter.hp = Math.max(0, fighter.hp - tick);
                        state.log.add(fighter.name + " теряет " + tick + " от «" + curse.name + "».");
                        pushEvent(state, "DOT", side, fighter, slotOf(side, fighter), side, fighter, slotOf(side, fighter),
                                0, null, "DOT", tick, false, false, fighter.hp == 0, "idle");
                    }
                }
                curse.turnsLeft -= 1;
                if (curse.turnsLeft > 0 && fighter.hp > 0) {
                    left.add(curse);
                }
            }
            fighter.curses = left;
        }
    }

    private void playPracticeAi(CardBattle battle) {
        if (battle == null || !battle.isPractice() || !"ACTIVE".equals(battle.getStatus())) {
            return;
        }
        if (!battle.getPlayer2Id().equals(battle.getTurnUserId())) {
            return;
        }
        UserAccount bot = users.findById(battle.getPlayer2Id()).orElse(null);
        if (bot == null || !training.isBot(bot)) {
            return;
        }
        BattleState state = read(battle);
        if ("PURSUIT".equals(state.phase)) {
            pursue(bot, battle.getPublicId(), random.nextBoolean() ? "PURSUE" : "RELEASE");
            return;
        }
        if ("DEFEND".equals(state.phase)) {
            defendAi(bot, battle, state);
            return;
        }
        if ("ROLL".equals(state.phase)) {
            roll(bot, battle.getPublicId());
            return;
        }
        AiSpell spell = chooseAiSpell(state.p2, state.p1);
        if (spell != null) {
            playSpell(bot, battle.getPublicId(), spell.handIndex, spell.targetSide, spell.targetSlot);
            return;
        }
        AiMove move = chooseAiMove(state.p2, state.p1);
        if (move == null) {
            state.log.add(bot.getUsername() + " пропускает заявку.");
            pushEvent(state, "SKIP", state.p2, null, -1, state.p2, null, -1, 0, null, null, 0, false, false, false, "idle");
            beginDeclare(battle, state, battle.getPlayer1Id());
            battle.setStateJson(write(state));
            battles.save(battle);
            return;
        }
        act(bot, battle.getPublicId(), move.actorSlot, move.action, move.skillSlot, move.targetSide, move.targetSlot);
    }

    private void defendAi(UserAccount bot, CardBattle battle, BattleState state) {
        BattleState.Fighter weakestAlly = weakestLiving(state.p2);
        if (weakestAlly != null && weakestAlly.hp * 2 <= weakestAlly.maxHp) {
            AiMove heal = findMove(state.p2, "HEAL", "ALLY", slotOf(state.p2, weakestAlly));
            if (heal != null) {
                defend(bot, battle.getPublicId(), "HEAL", heal.actorSlot, heal.skillSlot, null, "ALLY", heal.targetSlot);
                return;
            }
            AiSpell spell = findSpell(state.p2, "HEAL", "ALLY", slotOf(state.p2, weakestAlly));
            if (spell != null) {
                defend(bot, battle.getPublicId(), "SPELL", 0, 0, spell.handIndex, "ALLY", spell.targetSlot);
                return;
            }
        }
        BattleState.PendingAction pending = state.pending;
        if (pending != null && pending.hostile && "ENEMY".equals(pending.targetSide)) {
            BattleState.Fighter threatened = state.p2.boardCard(pending.targetSlot);
            BattleState.Fighter guard = findProtector(state.p2, threatened);
            if (threatened != null && guard != null) {
                defend(bot, battle.getPublicId(), "PROTECT", slotOf(state.p2, guard), 0, null, "ALLY", pending.targetSlot);
                return;
            }
        }
        defend(bot, battle.getPublicId(), "SKIP", 0, 0, null, "ALLY", 0);
    }

    private AiMove chooseAiMove(BattleState.Side me, BattleState.Side enemy) {
        BattleState.Fighter weakestEnemy = weakestLiving(enemy);
        BattleState.Fighter weakestAlly = weakestLiving(me);
        if (weakestEnemy == null) {
            return null;
        }
        if (weakestAlly != null && weakestAlly.hp * 2 <= weakestAlly.maxHp) {
            AiMove heal = findMove(me, "HEAL", "ALLY", slotOf(me, weakestAlly));
            if (heal != null) {
                return heal;
            }
        }
        AiMove attack = findMove(me, "ATTACK", "ENEMY", slotOf(enemy, reachableTarget(me, enemy, weakestEnemy)));
        if (attack != null) {
            BattleState.Fighter actor = me.boardCard(attack.actorSlot);
            BattleState.Fighter target = enemy.boardCard(attack.targetSlot);
            if (actor != null && target != null && !CardRules.reachesBackline(actor.classCode)
                    && "BACK".equals(target.row) && livingFront(enemy)) {
                BattleState.Fighter front = firstFront(enemy);
                if (front != null) {
                    return new AiMove(attack.actorSlot, attack.action, attack.skillSlot, "ENEMY", slotOf(enemy, front), attack.power);
                }
            }
            return attack;
        }
        BattleState.Fighter openMind = weakestUnarmored(enemy);
        if (openMind != null) {
            AiMove curse = findMove(me, "CURSE", "ENEMY", slotOf(enemy, openMind));
            if (curse != null) {
                return curse;
            }
        }
        return findMove(me, "HEAL", "ALLY", weakestAlly == null ? 0 : slotOf(me, weakestAlly));
    }

    private AiMove findMove(BattleState.Side side, String action, String targetSide, int targetSlot) {
        AiMove best = null;
        for (int slot = 0; slot < side.board.size(); slot++) {
            BattleState.Fighter actor = side.board.get(slot);
            if (actor == null || actor.hp <= 0 || actor.skills == null) {
                continue;
            }
            for (BattleState.SkillView skill : actor.skills) {
                if (!action.equals(skill.skillType)) {
                    continue;
                }
                int cost = skill.manaCost > 0 ? skill.manaCost : CardRules.manaCost(skill.slot, skill.skillType);
                if (actor.mana < cost) {
                    continue;
                }
                if (best == null || skill.power > best.power) {
                    best = new AiMove(slot, skill.skillType, skill.slot, targetSide, targetSlot, skill.power);
                }
            }
        }
        return best;
    }

    private BattleState.Fighter weakestLiving(BattleState.Side side) {
        BattleState.Fighter weakest = null;
        for (BattleState.Fighter fighter : side.board) {
            if (fighter == null || fighter.hp <= 0) {
                continue;
            }
            if (weakest == null || fighter.hp < weakest.hp) {
                weakest = fighter;
            }
        }
        return weakest;
    }

    private BattleState.Fighter weakestUnarmored(BattleState.Side side) {
        BattleState.Fighter weakest = null;
        for (BattleState.Fighter fighter : side.board) {
            if (fighter == null || fighter.hp <= 0 || CardRules.holdsMind(fighter.endurance)) {
                continue;
            }
            if (weakest == null || fighter.hp < weakest.hp) {
                weakest = fighter;
            }
        }
        return weakest;
    }

    private int applyHit(BattleState state, BattleState.Fighter target, int damage) {
        CardRules.Absorb hit = CardRules.absorb(damage, target.endurance);
        target.endurance = hit.armorLeft();
        if (target.maxEndurance < hit.armorLost() + hit.armorLeft()) {
            target.maxEndurance = hit.armorLost() + hit.armorLeft();
        }
        target.hp = Math.max(0, target.hp - hit.hpLost());
        if (hit.armorLost() > 0) {
            state.log.add(target.name + " теряет " + hit.armorLost() + " брони. Броня " + target.endurance
                    + (target.maxEndurance > 0 ? "/" + target.maxEndurance : "") + ".");
        }
        return hit.hpLost();
    }

    private int slotOf(BattleState.Side side, BattleState.Fighter fighter) {
        for (int slot = 0; slot < side.board.size(); slot++) {
            if (side.board.get(slot) == fighter) {
                return slot;
            }
        }
        return 0;
    }

    private record AiMove(int actorSlot, String action, int skillSlot, String targetSide, int targetSlot, int power) {
    }

    private record AiSpell(int handIndex, String targetSide, int targetSlot) {
    }

    public BattleState.Side hiddenSpells(BattleState.Side source) {
        BattleState.Side copy = new BattleState.Side();
        copy.userId = source.userId;
        copy.username = source.username;
        copy.heroCardId = source.heroCardId;
        copy.mana = source.mana;
        copy.maxMana = source.maxMana;
        copy.board = source.board;
        copy.reserve = source.reserve;
        copy.fallen = source.fallen;
        copy.comboNotes = source.comboNotes;
        copy.spellDeck = new ArrayList<>();
        copy.spellHand = new ArrayList<>();
        copy.spellDeckCount = source.spellDeck == null ? 0 : source.spellDeck.size();
        copy.spellHandCount = source.spellHand == null ? 0 : source.spellHand.size();
        return copy;
    }

    private void restoreSpells(BattleState.Side side, boolean missing) {
        if (side == null) {
            return;
        }
        if (side.spellDeck == null) {
            side.spellDeck = new ArrayList<>();
        }
        if (side.spellHand == null) {
            side.spellHand = new ArrayList<>();
        }
        if (missing && side.userId != null) {
            dealSpells(side, side.userId);
        }
        side.spellDeckCount = side.spellDeck.size();
        side.spellHandCount = side.spellHand.size();
    }

    private void dealSpells(BattleState.Side side, Long userId) {
        side.spellDeck = new ArrayList<>();
        side.spellHand = new ArrayList<>();
        for (SpellService.SpellView view : spells.deck(userId)) {
            side.spellDeck.add(spellCard(view));
        }
        Collections.shuffle(side.spellDeck, random);
        for (int i = 0; i < CardRules.SPELL_HAND_START; i++) {
            drawSpell(side, null);
        }
        side.spellDeckCount = side.spellDeck.size();
        side.spellHandCount = side.spellHand.size();
    }

    private BattleState.SpellCard spellCard(SpellService.SpellView view) {
        BattleState.SpellCard card = new BattleState.SpellCard();
        card.playerSpellId = view.playerSpellId();
        card.spellId = view.spellId();
        card.code = view.code();
        card.imageUrl = images.displayUrl(images.spellArtFile(view.code()));
        card.name = view.name();
        card.spellType = view.spellType();
        card.power = view.power();
        card.durationTurns = view.durationTurns();
        card.manaCost = view.manaCost();
        card.description = view.description();
        card.rarity = view.rarity();
        card.rarityLabel = view.rarityLabel();
        card.direct = CardRules.directSpell(view.spellType());
        return card;
    }

    private void drawSpell(BattleState.Side side, BattleState state) {
        if (side == null || side.spellDeck == null || side.spellHand == null) {
            return;
        }
        if (side.spellHand.size() >= CardRules.SPELL_HAND_MAX || side.spellDeck.isEmpty()) {
            side.spellDeckCount = side.spellDeck.size();
            side.spellHandCount = side.spellHand.size();
            return;
        }
        BattleState.SpellCard drawn = side.spellDeck.remove(0);
        side.spellHand.add(drawn);
        side.spellDeckCount = side.spellDeck.size();
        side.spellHandCount = side.spellHand.size();
        if (state != null) {
            state.log.add(side.username + " берёт заклинание из колоды. В руке " + side.spellHand.size() + ".");
        }
    }

    private BattleState.Fighter spellCaster(BattleState.Side side, int cost) {
        BattleState.Fighter hero = side.hero();
        if (hero != null && hero.hp > 0 && hero.mana >= cost) {
            return hero;
        }
        for (BattleState.Fighter fighter : side.board) {
            if (fighter != null && fighter.hp > 0 && fighter.mana >= cost) {
                return fighter;
            }
        }
        if (hero != null && hero.hp > 0) {
            return hero;
        }
        for (BattleState.Fighter fighter : side.board) {
            if (fighter != null && fighter.hp > 0) {
                return fighter;
            }
        }
        return null;
    }

    private AiSpell chooseAiSpell(BattleState.Side me, BattleState.Side enemy) {
        BattleState.Fighter weakestAlly = weakestLiving(me);
        BattleState.Fighter weakestEnemy = weakestLiving(enemy);
        if (weakestAlly != null && weakestAlly.hp * 2 <= weakestAlly.maxHp) {
            AiSpell heal = findSpell(me, "HEAL", "ALLY", slotOf(me, weakestAlly));
            if (heal != null) {
                return heal;
            }
        }
        if (weakestEnemy != null) {
            AiSpell damage = findSpell(me, "DAMAGE", "ENEMY", slotOf(enemy, weakestEnemy));
            // прямое заклинание само перехватит защитник при разборе
            if (damage != null) {
                return damage;
            }
            BattleState.Fighter openMind = weakestUnarmored(enemy);
            if (openMind != null) {
                AiSpell curse = findSpell(me, "DOT", "ENEMY", slotOf(enemy, openMind));
                if (curse != null) {
                    return curse;
                }
                return findSpell(me, "WEAKEN", "ENEMY", slotOf(enemy, openMind));
            }
            return null;
        }
        return null;
    }

    private AiSpell findSpell(BattleState.Side side, String type, String targetSide, int targetSlot) {
        if (side.spellHand == null) {
            return null;
        }
        AiSpell best = null;
        int bestPower = -1;
        for (int index = 0; index < side.spellHand.size(); index++) {
            BattleState.SpellCard spell = side.spellHand.get(index);
            if (spell == null || !type.equals(spell.spellType)) {
                continue;
            }
            BattleState.Fighter caster = spellCaster(side, spell.manaCost);
            if (caster == null || caster.mana < spell.manaCost) {
                continue;
            }
            if (spell.power > bestPower) {
                bestPower = spell.power;
                best = new AiSpell(index, targetSide, targetSlot);
            }
        }
        return best;
    }

    private void attachSpellArt(List<BattleState.SpellCard> cards) {
        if (cards == null) {
            return;
        }
        for (BattleState.SpellCard card : cards) {
            if (card == null) {
                continue;
            }
            if (card.code == null || card.code.isBlank()) {
                card.code = spells.codeOf(card.spellId);
            }
            card.imageUrl = images.displayUrl(images.spellArtFile(card.code));
            if ("HEAL".equals(card.spellType)) {
                card.manaCost = CardRules.healManaCost(card.power);
            }
        }
    }

    private void pushEvent(
            BattleState state,
            String kind,
            BattleState.Side actorSide,
            BattleState.Fighter actor,
            int actorSlot,
            BattleState.Side targetSide,
            BattleState.Fighter target,
            int targetSlot,
            int skillSlot,
            String spellCode,
            String skillType,
            int amount,
            boolean crit,
            boolean miss,
            boolean died,
            String pose
    ) {
        if (state.events == null) {
            state.events = new ArrayList<>();
        }
        BattleState.BattleEvent event = new BattleState.BattleEvent();
        event.seq = ++state.eventSeq;
        event.kind = kind;
        event.actorUserId = actorSide == null ? null : actorSide.userId;
        event.actorCardId = actor == null ? null : actor.playerCardId;
        event.actorSlot = actorSlot;
        event.targetUserId = targetSide == null ? null : targetSide.userId;
        event.targetCardId = target == null ? null : target.playerCardId;
        event.targetSlot = targetSlot;
        event.skillSlot = skillSlot;
        event.spellCode = spellCode;
        event.skillType = skillType;
        event.amount = amount;
        event.crit = crit;
        event.miss = miss;
        event.died = died;
        event.pose = pose;
        state.events.add(event);
        if (state.events.size() > 40) {
            state.events = new ArrayList<>(state.events.subList(state.events.size() - 40, state.events.size()));
        }
    }

    public BattleState.PendingAction visiblePending(BattleState state, Long viewerId) {
        if (state == null || state.pending == null) {
            return null;
        }
        if (viewerId != null && viewerId.equals(state.pending.actorUserId)) {
            BattleState.PendingAction copy = copyPending(state.pending);
            copy.hidden = false;
            return copy;
        }
        BattleState.PendingAction hidden = new BattleState.PendingAction();
        hidden.actorUserId = state.pending.actorUserId;
        hidden.actorSlot = state.pending.actorSlot;
        hidden.targetSide = "ALLY".equals(state.pending.targetSide) ? "ENEMY" : "ALLY";
        hidden.targetSlot = state.pending.targetSlot;
        hidden.hostile = state.pending.hostile;
        hidden.hidden = true;
        hidden.action = "HIDDEN";
        return hidden;
    }

    private BattleState.PendingAction copyPending(BattleState.PendingAction source) {
        BattleState.PendingAction copy = new BattleState.PendingAction();
        copy.actorUserId = source.actorUserId;
        copy.actorSlot = source.actorSlot;
        copy.action = source.action;
        copy.skillSlot = source.skillSlot;
        copy.spellHandIndex = source.spellHandIndex;
        copy.targetSide = source.targetSide;
        copy.targetSlot = source.targetSlot;
        copy.hostile = source.hostile;
        copy.hidden = source.hidden;
        copy.defendBonus = source.defendBonus;
        return copy;
    }

    private void requirePhase(BattleState state, String phase) {
        if (state.phase == null || !phase.equals(state.phase)) {
            throw new BusinessException("Сейчас другая фаза боя.");
        }
    }

    private void restoreRows(BattleState.Side side) {
        if (side == null || side.board == null) {
            return;
        }
        for (BattleState.Fighter fighter : side.board) {
            if (fighter != null && (fighter.guardingCardId == null)) {
                fighter.row = "LINE";
            }
        }
        side.rowsReady = true;
    }

    private void requireReach(BattleState.Fighter actor, BattleState.Side enemy, BattleState.Fighter target, boolean spell) {
        if (spell || CardRules.reachesBackline(actor.classCode)) {
            return;
        }
        if ("BACK".equals(target.row) && livingFront(enemy)) {
            throw new BusinessException("Сначала нужно пробить передний ряд.");
        }
    }

    private boolean livingFront(BattleState.Side side) {
        if (side == null || side.board == null) {
            return false;
        }
        for (BattleState.Fighter fighter : side.board) {
            if (fighter != null && fighter.hp > 0 && "FRONT".equals(fighter.row)) {
                return true;
            }
        }
        return false;
    }

    private void applyDefense(
            BattleState state,
            Long userId,
            String action,
            int actorSlot,
            int skillSlot,
            Integer spellHandIndex,
            String targetSide,
            int targetSlot
    ) {
        BattleState.Side me = state.sideOf(userId);
        if (action == null || action.isBlank() || "SKIP".equals(action)) {
            state.log.add(me.username + " не усиливает защиту.");
            return;
        }
        if ("PROTECT".equals(action)) {
            BattleState.Fighter guard = me.boardCard(actorSlot);
            BattleState.Fighter ally = me.boardCard(targetSlot);
            if (!CardRules.canProtect(guard)) {
                throw new BusinessException("Закрыть союзника может танк, воин, маг или герой с навыком защиты.");
            }
            if (ally == null || ally.hp <= 0) {
                throw new BusinessException("Выберите живого союзника для защиты.");
            }
            if (guard.playerCardId.equals(ally.playerCardId)) {
                throw new BusinessException("Защитник встаёт перед другой картой.");
            }
            spendMana(state, guard, CardRules.DEFEND_PROTECT_MANA);
            clearGuard(me, guard);
            guard.guardingCardId = ally.playerCardId;
            ally.guardedByCardId = guard.playerCardId;
            state.log.add(guard.name + " встаёт на защиту перед " + ally.name + ".");
            pushEvent(state, "GUARD", me, guard, actorSlot, me, ally, targetSlot, 0, null, "GUARD", 0, false, false, false, "cast");
            return;
        }
        if ("SPELL".equals(action)) {
            if (spellHandIndex == null) {
                throw new BusinessException("Выберите заклинание защиты.");
            }
            resolveSpell(state, userId, spellHandIndex, "ALLY", targetSlot);
            return;
        }
        if ("HEAL".equals(action)) {
            BattleState.Fighter actor = me.boardCard(actorSlot);
            if (actor == null || actor.hp <= 0) {
                throw new BusinessException("Выберите живую свою карту на столе.");
            }
            BattleState.SkillView skill = skillOf(actor, skillSlot, "HEAL");
            int cost = CardRules.skillManaCost(skill.skillType, skill.slot, skill.power, skill.manaCost);
            BattleState.Fighter target = me.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую союзную цель.");
            }
            spendMana(state, actor, cost);
            int healed = Math.min(skill.power, target.maxHp - target.hp);
            target.hp += healed;
            state.log.add(actor.name + " в защите лечит " + target.name + " на " + healed + ".");
            pushEvent(state, "HEAL", me, actor, actorSlot, me, target, targetSlot, skill.slot, null, "HEAL", healed, false, false, false, "cast");
            return;
        }
        if ("BUFF".equals(action)) {
            BattleState.Fighter actor = me.boardCard(actorSlot);
            BattleState.Fighter ally = me.boardCard(targetSlot);
            if (!CardRules.canBuff(actor)) {
                throw new BusinessException(actor != null && actor.hero
                        ? "У героя нет навыка усиления защиты."
                        : "Выберите живую свою карту, которая усиливает защиту.");
            }
            if (ally == null || ally.hp <= 0) {
                throw new BusinessException("Выберите живого союзника для усиления.");
            }
            spendMana(state, actor, CardRules.DEFEND_BUFF_MANA);
            if (state.pending != null) {
                state.pending.defendBonus = 2;
            }
            state.log.add(actor.name + " усиливает защиту " + ally.name + ". К защите добавится 2.");
            pushEvent(state, "BUFF", me, actor, actorSlot, me, ally, targetSlot, 0, null, "BUFF", 2, false, false, false, "cast");
            return;
        }
        throw new BusinessException("На защите можно усилить, полечить, закрыть союзника или пропустить.");
    }

    private void spendMana(BattleState state, BattleState.Fighter actor, int cost) {
        if (actor == null || actor.hp <= 0) {
            throw new BusinessException("Выберите живую свою карту на столе.");
        }
        if (actor.mana < cost) {
            throw new BusinessException("Не хватает манны. Нужно " + cost + ", есть " + actor.mana + ".");
        }
        actor.mana -= cost;
        state.log.add(actor.name + " тратит " + cost + " манны. Осталось " + actor.mana + ".");
    }

    private void resolvePending(CardBattle battle, BattleState state) {
        BattleState.PendingAction pending = state.pending;
        if (pending == null) {
            beginDeclare(battle, state, state.opponentOf(battle.getTurnUserId()).userId);
            return;
        }
        BattleState.Side actorSide = state.sideOf(pending.actorUserId);
        BattleState.Side targetSide = "ALLY".equals(pending.targetSide) ? actorSide : state.opponentOf(pending.actorUserId);
        BattleState.Fighter actor = actorSide.boardCard(pending.actorSlot);
        BattleState.Fighter target = targetSide.boardCard(pending.targetSlot);
        boolean hit = true;
        boolean crit = false;
        if (pending.hostile) {
            BattleState.Clash clash = state.lastClash;
            if (clash == null || !clash.attackRolled || !clash.defendRolled) {
                beginRoll(battle, state);
                return;
            }
            if (target != null) {
                BattleState.Fighter intercepted = intercept(actorSide, targetSide, actor, target, pending);
                if (intercepted != null && intercepted != target) {
                    state.log.add(intercepted.name + " принимает удар вместо " + target.name + ".");
                    target = intercepted;
                    pending.targetSlot = slotOf(targetSide, intercepted);
                }
            }
            clash.attackBonus = raceDiceBonus(actor, target);
            clash.attackTotal = clash.attackDie1 + clash.attackDie2 + clash.attackBonus;
            clash.defendTotal = clash.defendDie1 + clash.defendDie2 + Math.max(0, pending.defendBonus);
            clash.contested = true;
            clash.hit = clash.attackTotal > clash.defendTotal;
            hit = clash.hit;
            crit = hit && clash.attackDie1 == clash.attackDie2;
            String passed = "ATTACK".equals(pending.action) ? ". Удар прошёл." : ". Действие прошло.";
            String attackRoll = clash.attackDie1 + "+" + clash.attackDie2
                    + (clash.attackBonus > 0 ? "+" + clash.attackBonus + " раса" : "")
                    + " = " + clash.attackTotal;
            clash.summary = "Атака " + clash.attackTotal + " против защиты " + clash.defendTotal
                    + (pending.defendBonus > 0 ? " (усиление +" + pending.defendBonus + ")" : "")
                    + (hit ? passed : ". Защита удержала.");
            state.lastClash = clash;
            state.log.add(clash.summary + " Кубики атаки " + attackRoll
                    + ", защиты " + clash.defendDie1 + "+" + clash.defendDie2 + ".");
        } else {
            state.lastClash = null;
        }
        if (!hit) {
            if (actor != null && target != null) {
                pushEvent(state, "MISS", actorSide, actor, pending.actorSlot, targetSide, target, pending.targetSlot,
                        pending.skillSlot, null, pending.action, 0, false, true, false, "attack");
            }
        } else if ("SPELL".equals(pending.action)) {
            if (pending.spellHandIndex != null) {
                resolveSpellAt(state, pending.actorUserId, pending.spellHandIndex, pending.targetSide, pending.targetSlot, target);
            }
        } else {
            resolveSkillAt(state, pending, actor, target, crit);
        }
        Long nextAttacker = state.opponentOf(pending.actorUserId).userId;
        state.pending = null;
        if (finishIfNeeded(battle, state, pending.actorUserId)) {
            return;
        }
        beginDeclare(battle, state, nextAttacker);
    }

    private void resolveSkillAt(
            BattleState state,
            BattleState.PendingAction pending,
            BattleState.Fighter actor,
            BattleState.Fighter target,
            boolean crit
    ) {
        BattleState.Side me = state.sideOf(pending.actorUserId);
        BattleState.Side enemy = state.opponentOf(pending.actorUserId);
        if (actor == null || actor.hp <= 0 || target == null || target.hp <= 0) {
            state.log.add("Заявленное действие сорвалось: цель или исполнитель уже пали.");
            return;
        }
        BattleState.SkillView skill = skillOf(actor, pending.skillSlot, pending.action);
        if ("CURSE".equals(pending.action) && CardRules.holdsMind(target.endurance)) {
            state.log.add(target.name + " держит броню. «" + skill.name + "» не действует на разум.");
            return;
        }
        int cost = skill.manaCost > 0 ? skill.manaCost : CardRules.manaCost(skill.slot, skill.skillType);
        if (actor.mana < cost) {
            state.log.add(actor.name + " не может оплатить заявленное действие.");
            return;
        }
        actor.mana -= cost;
        state.log.add(actor.name + " тратит " + cost + " манны. Осталось " + actor.mana + ".");
        if ("HEAL".equals(pending.action)) {
            int healed = Math.min(skill.power, target.maxHp - target.hp);
            target.hp += healed;
            state.log.add(actor.name + " лечит " + target.name + " на " + healed + ".");
            pushEvent(state, "HEAL", me, actor, pending.actorSlot, me, target, pending.targetSlot, skill.slot, null, "HEAL", healed, false, false, false, "cast");
            return;
        }
        if ("CURSE".equals(pending.action)) {
            BattleState.Curse curse = new BattleState.Curse();
            curse.name = skill.name;
            curse.kind = curseKind(skill);
            curse.power = skill.power;
            curse.turnsLeft = Math.max(1, skill.durationTurns);
            target.curses.add(curse);
            state.log.add(actor.name + " накладывает «" + skill.name + "» на " + target.name
                    + " на " + curse.turnsLeft + " ход(а).");
            pushEvent(state, "CURSE", me, actor, pending.actorSlot, enemy, target, pending.targetSlot, skill.slot, null, "CURSE", curse.power, false, false, false, "cast");
            return;
        }
        int dealt = hit(actor, target, skill.power);
        if (target.hero) {
            dealt = Math.max(1, dealt - HeroTree.guard(target.heroCode, target.wardRank));
        }
        if (crit) {
            dealt = Math.max(dealt + 1, (int) Math.ceil(dealt * 1.5));
        }
        int hpLost = applyHit(state, target, dealt);
        if (crit) {
            int before = actor.mana;
            actor.mana = CardRules.gainMana(actor.mana, CardRules.CRIT_MANA);
            state.log.add(actor.name + " наносит критический удар " + target.name + " на " + hpLost
                    + ". Манна карты резко растёт: " + before + " → " + actor.mana + ".");
        } else {
            state.log.add(actor.name + " бьёт " + target.name + " на " + hpLost + ".");
        }
        dealt = hpLost;
        boolean died = target.hp == 0;
        if (died) {
            state.log.add(target.name + " падает.");
            clearGuard(enemy, target);
            clearGuard(me, target);
        }
        pushEvent(state, crit ? "CRIT" : "ATTACK", me, actor, pending.actorSlot, enemy, target, pending.targetSlot, skill.slot, null, "ATTACK", dealt, crit, false, died, "attack");
    }

    private void resolveSpell(BattleState state, Long userId, int handIndex, String targetSide, int targetSlot) {
        resolveSpellAt(state, userId, handIndex, targetSide, targetSlot, null);
    }

    private void resolveSpellAt(
            BattleState state,
            Long userId,
            int handIndex,
            String targetSide,
            int targetSlot,
            BattleState.Fighter forcedTarget
    ) {
        BattleState.Side me = state.sideOf(userId);
        BattleState.Side enemy = state.opponentOf(userId);
        if (me.spellHand == null || handIndex < 0 || handIndex >= me.spellHand.size()) {
            throw new BusinessException("Выберите заклинание из руки.");
        }
        BattleState.SpellCard spell = me.spellHand.get(handIndex);
        BattleState.Fighter caster = spellCaster(me, spell.manaCost);
        if (caster == null) {
            throw new BusinessException("Нет живой карты, которая может заплатить манну за заклинание.");
        }
        if (caster.mana < spell.manaCost) {
            throw new BusinessException("Не хватает манны. Нужно " + spell.manaCost + ", есть " + caster.mana + ".");
        }
        if (("WEAKEN".equals(spell.spellType) || "DOT".equals(spell.spellType) || CardRules.mindEffect(spell.spellType))) {
            BattleState.Fighter mindTarget = forcedTarget != null ? forcedTarget : enemy.boardCard(targetSlot);
            if (mindTarget != null && CardRules.holdsMind(mindTarget.endurance)) {
                state.log.add(mindTarget.name + " держит броню. «" + spell.name + "» не действует на разум.");
                return;
            }
        }
        caster.mana -= spell.manaCost;
        if ("HEAL".equals(spell.spellType)) {
            if (!"ALLY".equals(targetSide)) {
                throw new BusinessException("Лечение применяется к своей карте.");
            }
            BattleState.Fighter target = me.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую союзную цель.");
            }
            int healed = Math.min(spell.power, target.maxHp - target.hp);
            target.hp += healed;
            state.log.add(me.username + " играет «" + spell.name + "»: " + target.name + " восстанавливает " + healed + ".");
            pushEvent(state, "SPELL_HEAL", me, caster, slotOf(me, caster), me, target, targetSlot, 0, spell.code, "HEAL", healed, false, false, false, "cast");
        } else if ("WEAKEN".equals(spell.spellType) || "DOT".equals(spell.spellType)) {
            if (!"ENEMY".equals(targetSide)) {
                throw new BusinessException("Проклятие накладывается на карту соперника.");
            }
            BattleState.Fighter target = forcedTarget != null ? forcedTarget : enemy.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую вражескую цель.");
            }
            BattleState.Curse curse = new BattleState.Curse();
            curse.name = spell.name;
            curse.kind = spell.spellType;
            curse.power = spell.power;
            curse.turnsLeft = Math.max(1, spell.durationTurns);
            target.curses.add(curse);
            state.log.add(me.username + " играет «" + spell.name + "» на " + target.name
                    + " на " + curse.turnsLeft + " ход(а).");
            pushEvent(state, "SPELL_CURSE", me, caster, slotOf(me, caster), enemy, target, slotOf(enemy, target), 0, spell.code, spell.spellType, curse.power, false, false, false, "cast");
        } else {
            if (!"ENEMY".equals(targetSide)) {
                throw new BusinessException("Заклинание бьёт по карте соперника.");
            }
            BattleState.Fighter target = forcedTarget != null ? forcedTarget : enemy.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую вражескую цель.");
            }
            int dealt = applyHit(state, target, spell.power);
            state.log.add(me.username + " играет «" + spell.name + "» и наносит " + dealt + " урона " + target.name + ".");
            boolean died = target.hp == 0;
            if (died) {
                state.log.add(target.name + " падает.");
                clearGuard(enemy, target);
            }
            pushEvent(state, "SPELL_ATTACK", me, caster, slotOf(me, caster), enemy, target, slotOf(enemy, target), 0, spell.code, "ATTACK", dealt, false, false, died, "cast");
        }
        me.spellHand.remove(handIndex);
        me.spellHandCount = me.spellHand.size();
        state.log.add(caster.name + " тратит " + spell.manaCost + " манны на заклинание. Осталось " + caster.mana + ".");
    }

    private BattleState.Fighter intercept(
            BattleState.Side actorSide,
            BattleState.Side targetSide,
            BattleState.Fighter actor,
            BattleState.Fighter target,
            BattleState.PendingAction pending
    ) {
        boolean spell = "SPELL".equals(pending.action);
        boolean direct = !spell || CardRules.directSpell(spellTypeOf(actorSide, pending));
        if (spell && !direct) {
            return target;
        }
        if (target.guardedByCardId != null) {
            BattleState.Fighter guard = findByCardId(targetSide, target.guardedByCardId);
            if (guard != null && guard.hp > 0 && guard != target) {
                return guard;
            }
        }
        if (direct && "BACK".equals(target.row) && livingFront(targetSide)
                && (spell || actor == null || !CardRules.reachesBackline(actor.classCode))) {
            return firstFront(targetSide);
        }
        return target;
    }

    private String spellTypeOf(BattleState.Side side, BattleState.PendingAction pending) {
        if (side.spellHand == null || pending.spellHandIndex == null
                || pending.spellHandIndex < 0 || pending.spellHandIndex >= side.spellHand.size()) {
            return "DAMAGE";
        }
        return side.spellHand.get(pending.spellHandIndex).spellType;
    }

    private BattleState.Fighter reachableTarget(BattleState.Side me, BattleState.Side enemy, BattleState.Fighter preferred) {
        if (preferred == null) {
            return firstFront(enemy);
        }
        boolean anyRanged = false;
        for (BattleState.Fighter fighter : me.board) {
            if (fighter != null && fighter.hp > 0 && CardRules.reachesBackline(fighter.classCode)) {
                anyRanged = true;
                break;
            }
        }
        if (!anyRanged && "BACK".equals(preferred.row) && livingFront(enemy)) {
            BattleState.Fighter front = firstFront(enemy);
            return front == null ? preferred : front;
        }
        return preferred;
    }

    private BattleState.Fighter firstFront(BattleState.Side side) {
        for (BattleState.Fighter fighter : side.board) {
            if (fighter != null && fighter.hp > 0 && "FRONT".equals(fighter.row)) {
                return fighter;
            }
        }
        return weakestLiving(side);
    }

    private BattleState.Fighter findByCardId(BattleState.Side side, Long cardId) {
        if (side == null || cardId == null) {
            return null;
        }
        for (BattleState.Fighter fighter : side.board) {
            if (fighter != null && cardId.equals(fighter.playerCardId)) {
                return fighter;
            }
        }
        return null;
    }

    private BattleState.Fighter findProtector(BattleState.Side side, BattleState.Fighter threatened) {
        if (side == null || threatened == null) {
            return null;
        }
        for (BattleState.Fighter fighter : side.board) {
            if (fighter != null && fighter != threatened && CardRules.canProtect(fighter)
                    && fighter.mana >= CardRules.DEFEND_PROTECT_MANA) {
                return fighter;
            }
        }
        return null;
    }

    private void clearSideGuards(BattleState.Side side) {
        if (side == null || side.board == null) {
            return;
        }
        for (BattleState.Fighter fighter : side.board) {
            if (fighter == null) {
                continue;
            }
            fighter.guardingCardId = null;
            fighter.guardedByCardId = null;
        }
    }

    private void clearGuard(BattleState.Side side, BattleState.Fighter fighter) {
        if (side == null || fighter == null) {
            return;
        }
        if (fighter.guardingCardId != null) {
            BattleState.Fighter ally = findByCardId(side, fighter.guardingCardId);
            if (ally != null) {
                ally.guardedByCardId = null;
            }
            fighter.guardingCardId = null;
        }
        if (fighter.guardedByCardId != null) {
            BattleState.Fighter guard = findByCardId(side, fighter.guardedByCardId);
            if (guard != null) {
                guard.guardingCardId = null;
            }
            fighter.guardedByCardId = null;
        }
    }

    private void buryFallen(BattleState state, BattleState.Side side, boolean practice) {
        if (practice || side == null || side.userId == null) {
            return;
        }
        for (BattleState.Fighter fighter : side.board) {
            if (fighter == null || fighter.hp > 0 || fighter.hero) {
                continue;
            }
            game.buryFallenCard(side.userId, fighter.playerCardId);
            state.log.add(fighter.name + " погибает и покидает коллекцию.");
        }
        BattleState.Fighter hero = side.hero();
        if (hero != null && hero.hp <= 0) {
            state.log.add(hero.name + " возвращается в колоду.");
        }
    }

    private void afterDefense(CardBattle battle, BattleState state) {
        BattleState.PendingAction pending = state.pending;
        if (pending != null && pending.hostile) {
            beginRoll(battle, state);
            return;
        }
        resolvePending(battle, state);
    }

    private void beginRoll(CardBattle battle, BattleState state) {
        BattleState.PendingAction pending = state.pending;
        BattleState.Clash clash = new BattleState.Clash();
        clash.contested = true;
        clash.attackUserId = pending == null ? battle.getTurnUserId() : pending.actorUserId;
        clash.defendUserId = state.opponentOf(clash.attackUserId).userId;
        state.lastClash = clash;
        state.phase = "ROLL";
        battle.setTurnUserId(clash.attackUserId);
        battle.setTurnStartedAt(Instant.now());
        state.log.add("Защита сыграна. Атакующий бросает два кубика.");
    }

    private void applyRoll(CardBattle battle, BattleState state, Long userId) {
        BattleState.Clash clash = state.lastClash;
        if (clash == null || state.pending == null || !state.pending.hostile) {
            throw new BusinessException("Сейчас нечего бросать.");
        }
        if (userId.equals(clash.attackUserId) && !clash.attackRolled) {
            clash.attackDie1 = CardRules.rollDie(random);
            clash.attackDie2 = CardRules.rollDie(random);
            clash.attackRolled = true;
            clash.attackTotal = clash.attackDie1 + clash.attackDie2;
            state.log.add(game.username(userId) + " бросает на атаку " + clash.attackDie1 + "+" + clash.attackDie2 + ".");
            if (!clash.defendRolled) {
                battle.setTurnUserId(clash.defendUserId);
                battle.setTurnStartedAt(Instant.now());
                state.log.add("Защищающийся бросает два кубика.");
                return;
            }
        } else if (userId.equals(clash.defendUserId) && clash.attackRolled && !clash.defendRolled) {
            clash.defendDie1 = CardRules.rollDie(random);
            clash.defendDie2 = CardRules.rollDie(random);
            clash.defendRolled = true;
            clash.defendTotal = clash.defendDie1 + clash.defendDie2;
            state.log.add(game.username(userId) + " бросает на защиту " + clash.defendDie1 + "+" + clash.defendDie2 + ".");
        } else {
            throw new BusinessException("Ваш бросок уже сделан.");
        }
        resolvePending(battle, state);
    }

    private void autoRoll(CardBattle battle, BattleState state) {
        BattleState.Clash clash = state.lastClash;
        if (clash == null) {
            resolvePending(battle, state);
            return;
        }
        if (!clash.attackRolled) {
            applyRoll(battle, state, clash.attackUserId);
            clash = state.lastClash;
        }
        if (clash != null && clash.attackRolled && !clash.defendRolled && "ROLL".equals(state.phase)) {
            applyRoll(battle, state, clash.defendUserId);
        }
    }

    private int rollPair(BattleState state, String username) {
        int first = CardRules.rollDie(random);
        int second = CardRules.rollDie(random);
        int total = first + second;
        state.log.add(username + " бросает " + first + "+" + second + " = " + total + ".");
        return total;
    }

    private String write(BattleState state) {
        try {
            return mapper.writeValueAsString(state);
        } catch (JsonProcessingException ex) {
            throw new BusinessException("Не удалось сохранить состояние боя.");
        }
    }
}
