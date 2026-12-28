package ru.mvp.rpgsite.cards;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.UserAccount;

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
        this.mapper = mapper.copy()
                .setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
                .setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE)
                .setVisibility(PropertyAccessor.IS_GETTER, JsonAutoDetect.Visibility.NONE);
    }

    @Transactional
    public CardBattle start(Long player1Id, Long player2Id) {
        CardBattle battle = new CardBattle();
        battle.setPublicId(UUID.randomUUID().toString());
        battle.setPlayer1Id(player1Id);
        battle.setPlayer2Id(player2Id);
        battle.setStatus("ACTIVE");
        battle.setTurnUserId(player1Id);
        battle.setTurnStartedAt(Instant.now());
        BattleState state = new BattleState();
        state.p1 = buildSide(player1Id);
        state.p2 = buildSide(player2Id);
        gainTurnMana(state.p1, state);
        state.log.add("Бой начался. Первым ходит " + state.p1.username + ".");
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
        if (battle.getStateJson() != null && !battle.getStateJson().contains("\"hero\":")) {
            BattleState state = read(battle);
            battle.setStateJson(write(state));
            battles.save(battle);
        }
        expireIfNeeded(battle);
        return battle;
    }

    public BattleState read(CardBattle battle) {
        try {
            BattleState state = mapper.readValue(battle.getStateJson(), BattleState.class);
            boolean legacy = battle.getStateJson() == null || !battle.getStateJson().contains("\"hero\":");
            migrateCardMana(state.p1, legacy);
            migrateCardMana(state.p2, legacy);
            restoreHero(state.p1);
            restoreHero(state.p2);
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
        actor.mana -= cost;
        state.log.add(actor.name + " тратит " + cost + " манны. Осталось " + actor.mana + ".");
        if ("HEAL".equals(action)) {
            if (!"ALLY".equals(targetSide)) {
                throw new BusinessException("Лечение применяется к своей карте.");
            }
            BattleState.Fighter target = me.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую союзную цель.");
            }
            int healed = Math.min(skill.power, target.maxHp - target.hp);
            target.hp += healed;
            state.log.add(actor.name + " лечит " + target.name + " на " + healed + ".");
        } else if ("CURSE".equals(action)) {
            if (!"ENEMY".equals(targetSide)) {
                throw new BusinessException("Проклятие накладывается на карту соперника.");
            }
            BattleState.Fighter target = enemy.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую вражескую цель.");
            }
            BattleState.Curse curse = new BattleState.Curse();
            curse.name = skill.name;
            curse.kind = skill.slot == 5 ? "DOT" : "WEAKEN";
            curse.power = skill.power;
            curse.turnsLeft = Math.max(1, skill.durationTurns);
            target.curses.add(curse);
            state.log.add(actor.name + " накладывает «" + skill.name + "» на " + target.name
                    + " на " + curse.turnsLeft + " ход(а).");
        } else {
            if (!"ENEMY".equals(targetSide)) {
                throw new BusinessException("Удар наносится по карте соперника.");
            }
            BattleState.Fighter target = enemy.boardCard(targetSlot);
            if (target == null || target.hp <= 0) {
                throw new BusinessException("Выберите живую вражескую цель.");
            }
            if (random.nextInt(100) >= actor.accuracy) {
                state.log.add(actor.name + " промахивается по " + target.name
                        + ". Меткость " + actor.accuracy + "%, шанс промаха " + actor.missChance + "%.");
            } else {
                int dealt = hit(actor, target, skill.power);
                if (target.hero && target.wardRank >= 2) {
                    dealt = Math.max(1, dealt - 2);
                }
                boolean crit = random.nextInt(100) < CardRules.CRIT_CHANCE + (actor.hero && actor.bladeRank >= 2 ? 5 : 0);
                if (crit) {
                    dealt = Math.max(dealt + 1, (int) Math.ceil(dealt * 1.5));
                }
                target.hp = Math.max(0, target.hp - dealt);
                if (crit) {
                    int before = actor.mana;
                    actor.mana = CardRules.gainMana(actor.mana, CardRules.CRIT_MANA);
                    state.log.add(actor.name + " наносит критический удар " + target.name + " на " + dealt
                            + ". Манна карты резко растёт: " + before + " → " + actor.mana + ".");
                } else {
                    state.log.add(actor.name + " бьёт " + target.name + " на " + dealt + ".");
                }
                if (target.hp == 0) {
                    state.log.add(target.name + " падает.");
                }
            }
        }
        refill(me);
        refill(enemy);
        if (finishIfNeeded(battle, state, user.getId())) {
            battle.setStateJson(write(state));
            return battles.save(battle);
        }
        Long next = enemy.userId;
        passTurn(battle, state, next);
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
        Long winner = battle.getPlayer1Id().equals(user.getId()) ? battle.getPlayer2Id() : battle.getPlayer1Id();
        state.log.add(user.getUsername() + " сдаётся.");
        close(battle, state, winner, false);
        battle.setStateJson(write(state));
        return battles.save(battle);
    }

    @Transactional(readOnly = true)
    public CardReward rewardOf(Long battleId) {
        return rewards.findByBattleId(battleId).orElse(null);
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
        state.log.add(username + " не успел сделать ход за 2 минуты. Ход переходит сопернику.");
        Long next = battle.getTurnUserId().equals(battle.getPlayer1Id()) ? battle.getPlayer2Id() : battle.getPlayer1Id();
        passTurn(battle, state, next);
        battle.setStateJson(write(state));
        battles.save(battle);
    }

    private void passTurn(CardBattle battle, BattleState state, Long next) {
        battle.setTurnUserId(next);
        battle.setTurnStartedAt(Instant.now());
        state.round += 1;
        gainTurnMana(state.sideOf(next), state);
        tickCurses(state.sideOf(next), state);
        refill(state.p1);
        refill(state.p2);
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
            grantWinCards(winner.getUserId());
            game.grantHeroPoint(winner.getUserId());
            state.log.add("Победитель получает 1 очко героя.");
            CardCatalog dropped = rollDrop();
            PlayerCard owned = game.grantCard(winner.getUserId(), dropped);
            CardReward reward = new CardReward();
            reward.setBattleId(battle.getId());
            reward.setUserId(winner.getUserId());
            reward.setCatalogId(dropped.getId());
            reward.setPlayerCardId(owned.getId());
            rewards.save(reward);
            state.log.add("Победитель получает карту: " + dropped.getName()
                    + " · " + CardRules.raceName(dropped.getRaceCode())
                    + " · " + CardRules.rarityLabel(dropped.getRarity()) + ".");
        }
        ratings.save(r1);
        ratings.save(r2);
    }

    private void grantWinCards(Long userId) {
        for (CardGameService.CardView card : game.deck(userId)) {
            PlayerCard playerCard = playerCards.findById(card.playerCardId()).orElse(null);
            if (playerCard == null) {
                continue;
            }
            playerCard.setWins(playerCard.getWins() + 1);
            CardCatalog catalogCard = catalog.findById(playerCard.getCatalogId()).orElse(null);
            if (catalogCard != null) {
                int extra = Math.max(0, playerCard.getStars() - 1);
                playerCard.setRating(CardRules.cardRating(
                        catalogCard.getStrength() + extra,
                        catalogCard.getIntellect() + extra,
                        catalogCard.getDamage() + extra,
                        catalogCard.getDurability() + extra * 2,
                        playerCard.getStars(),
                        playerCard.getWins()
                ));
            }
            playerCards.save(playerCard);
        }
    }

    private CardCatalog rollDrop() {
        int roll = random.nextInt(100);
        String rarity = roll < 70 ? "RARE" : roll < 95 ? "EPIC" : "LEGENDARY";
        List<CardCatalog> pool = catalog.findByActiveTrueAndDropEnabledTrueAndRarity(rarity);
        if (pool.isEmpty()) {
            pool = catalog.findByActiveTrueAndDropEnabledTrueAndRarity("RARE");
        }
        if (pool.isEmpty()) {
            throw new BusinessException("Пул выпадения пуст. Добавьте карты в админке.");
        }
        // Пул не зависит от расы главного героя: после боя может выпасть персонаж любой расы.
        return pool.get(random.nextInt(pool.size()));
    }

    private BattleState.Side buildSide(Long userId) {
        BattleState.Side side = new BattleState.Side();
        side.userId = userId;
        side.username = game.username(userId);
        List<CardGameService.CardView> deck = game.deck(userId);
        if (deck.size() != CardRules.DECK_SIZE) {
            throw new BusinessException("У игрока " + side.username + " нет сохранённой колоды из 5 карт.");
        }
        side.heroCardId = deck.get(0).playerCardId();
        List<BattleState.Fighter> all = new ArrayList<>();
        for (CardGameService.CardView card : deck) {
            all.add(fighter(card));
        }
        CardCombo.Result combo = CardCombo.apply(all);
        side.comboNotes = new ArrayList<>(combo.lines());
        attachHero(all.get(0), game.ensureHero(userId));
        all.forEach(this::enrichSideFighter);
        int board = Math.min(CardRules.BOARD_SIZE, all.size());
        side.board.addAll(all.subList(0, board));
        side.reserve.addAll(all.subList(board, all.size()));
        return side;
    }

    private void attachHero(BattleState.Fighter fighter, PlayerHero hero) {
        fighter.hero = true;
        fighter.bladeRank = hero.getBladeRank();
        fighter.wardRank = hero.getWardRank();
        fighter.willRank = hero.getWillRank();
        fighter.skills.removeIf(skill -> skill.slot >= HeroTree.BLADE_SLOT);
        if (hero.getBladeRank() >= 1) {
            fighter.skills.add(heroSkill(
                    HeroTree.BLADE_SLOT,
                    "Клинок героя",
                    "ATTACK",
                    hero.getBladeRank() >= 3 ? 6 : 3 + hero.getBladeRank(),
                    0,
                    hero.getBladeRank() >= 3 ? 3 : 2
            ));
        }
        if (hero.getWardRank() >= 1) {
            fighter.skills.add(heroSkill(
                    HeroTree.WARD_SLOT,
                    "Оберег героя",
                    "HEAL",
                    hero.getWardRank() >= 3 ? 7 : 4,
                    0,
                    2
            ));
        }
        if (hero.getWillRank() >= 1) {
            fighter.skills.add(heroSkill(
                    HeroTree.WILL_SLOT,
                    "Воля героя",
                    "CURSE",
                    hero.getWillRank() >= 3 ? 5 : 3,
                    hero.getWillRank() >= 3 ? 3 : 2,
                    3
            ));
        }
        enrichSideFighter(fighter);
    }

    private BattleState.SkillView heroSkill(int slot, String name, String type, int power, int duration, int cost) {
        BattleState.SkillView view = new BattleState.SkillView();
        view.slot = slot;
        view.name = name;
        view.skillType = type;
        view.power = power;
        view.durationTurns = duration;
        view.manaCost = cost;
        view.description = name;
        return view;
    }

    private BattleState.Fighter fighter(CardGameService.CardView card) {
        BattleState.Fighter fighter = new BattleState.Fighter();
        fighter.playerCardId = card.playerCardId();
        fighter.catalogId = card.catalogId();
        fighter.name = card.name();
        fighter.raceCode = card.raceCode();
        fighter.raceName = card.raceName();
        fighter.rarity = card.rarity();
        fighter.description = card.description();
        fighter.stars = card.stars();
        fighter.strength = card.strength();
        fighter.intellect = card.intellect();
        fighter.damage = card.damage();
        fighter.hp = card.durability();
        fighter.maxHp = card.durability();
        fighter.mana = CardRules.START_MANA;
        fighter.maxMana = CardRules.MAX_MANA;
        fighter.imageUrl = card.imageUrl();
        for (CardGameService.SkillLine skill : card.skills()) {
            if (!skill.open()) {
                continue;
            }
            BattleState.SkillView view = new BattleState.SkillView();
            view.slot = skill.slot();
            view.name = skill.name();
            view.skillType = skill.skillType();
            view.power = skill.power();
            view.durationTurns = skill.durationTurns();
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
        PlayerHero progress = game.ensureHero(side.userId);
        hero.skills.removeIf(skill -> skill.slot >= HeroTree.BLADE_SLOT);
        attachHero(hero, progress);
    }

    private void gainTurnMana(BattleState.Side side, BattleState state) {
        for (BattleState.Fighter fighter : side.all()) {
            if (fighter.hp <= 0) {
                continue;
            }
            int gain = CardRules.TURN_MANA + (fighter.hero && fighter.willRank >= 2 ? 1 : 0);
            int before = fighter.mana;
            fighter.mana = CardRules.gainMana(fighter.mana, gain);
            if (fighter.mana != before) {
                state.log.add(fighter.name + " получает " + (fighter.mana - before)
                        + " манны. Сейчас " + fighter.mana + "/" + fighter.maxMana + ".");
            }
        }
    }

    private void attachImage(BattleState.Fighter fighter) {
        if (fighter == null || fighter.catalogId == null) {
            return;
        }
        catalog.findById(fighter.catalogId).ifPresent(card -> {
            if (card.getImageFile() != null && images.exists(card.getImageFile())) {
                fighter.imageUrl = "/cards/images/" + card.getImageFile();
            }
        });
    }

    private void enrichSideFighter(BattleState.Fighter fighter) {
        if (fighter == null) {
            return;
        }
        fighter.accuracy = CardRules.accuracy(fighter.intellect);
        fighter.missChance = CardRules.missChance(fighter.intellect);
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
        int bladeBonus = fighter.hero && fighter.bladeRank >= 2 ? 2 : 0;
        int[] range = CardRules.damageRange(
                fighter.strength, fighter.intellect, fighter.damage, attackPower + bladeBonus, weaken, 1.0);
        fighter.attackMin = range[0];
        fighter.attackMax = range[1];
        for (BattleState.SkillView skill : fighter.skills) {
            if (skill.manaCost <= 0) {
                skill.manaCost = CardRules.manaCost(skill.slot, skill.skillType);
            }
            skill.effect = CardRules.skillEffect(
                    skill.skillType,
                    skill.slot,
                    skill.power + ("ATTACK".equals(skill.skillType) ? bladeBonus : 0),
                    skill.durationTurns,
                    fighter.strength,
                    fighter.intellect,
                    fighter.damage,
                    skill.manaCost
            );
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

    private int hit(BattleState.Fighter actor, BattleState.Fighter target, int skillPower) {
        double multiplier = matchups.findByAttackerCodeAndDefenderCode(actor.raceCode, target.raceCode)
                .map(row -> row.getMultiplier().doubleValue())
                .orElse(1.0);
        int weaken = actor.curses.stream()
                .filter(curse -> "WEAKEN".equals(curse.kind))
                .mapToInt(curse -> curse.power)
                .sum();
        int bonus = actor.hero && actor.bladeRank >= 2 ? 2 : 0;
        int[] range = CardRules.damageRange(
                actor.strength, actor.intellect, actor.damage, skillPower + bonus, weaken, multiplier);
        return range[0] + random.nextInt(range[1] - range[0] + 1);
    }

    private void tickCurses(BattleState.Side side, BattleState state) {
        for (BattleState.Fighter fighter : side.board) {
            List<BattleState.Curse> left = new ArrayList<>();
            for (BattleState.Curse curse : fighter.curses) {
                if ("DOT".equals(curse.kind) && fighter.hp > 0) {
                    fighter.hp = Math.max(0, fighter.hp - curse.power);
                    state.log.add(fighter.name + " теряет " + curse.power + " от «" + curse.name + "».");
                }
                curse.turnsLeft -= 1;
                if (curse.turnsLeft > 0 && fighter.hp > 0) {
                    left.add(curse);
                }
            }
            fighter.curses = left;
        }
    }

    private void refill(BattleState.Side side) {
        List<BattleState.Fighter> alive = new ArrayList<>();
        for (BattleState.Fighter fighter : side.board) {
            if (fighter.hp > 0) {
                alive.add(fighter);
            } else {
                side.fallen.add(fighter);
            }
        }
        side.board = alive;
        while (side.board.size() < CardRules.BOARD_SIZE && !side.reserve.isEmpty()) {
            side.board.add(side.reserve.remove(0));
        }
    }

    private String write(BattleState state) {
        try {
            return mapper.writeValueAsString(state);
        } catch (JsonProcessingException ex) {
            throw new BusinessException("Не удалось сохранить состояние боя.");
        }
    }
}
