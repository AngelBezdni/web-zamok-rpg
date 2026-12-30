package ru.mvp.rpgsite.world;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import ru.mvp.rpgsite.cards.BattleState;
import ru.mvp.rpgsite.cards.CardBattle;
import ru.mvp.rpgsite.cards.CardBattleChat;
import ru.mvp.rpgsite.cards.CardBattleService;
import ru.mvp.rpgsite.cards.CardRules;
import ru.mvp.rpgsite.user.UserAccount;

@Service
public class BattleSnapshotService {

    private final CardBattleService battles;

    public BattleSnapshotService(CardBattleService battles) {
        this.battles = battles;
    }

    public Map<String, Object> snapshot(UserAccount user, CardBattle battle, String error) {
        BattleState state = battles.read(battle);
        BattleState.Side me = state.sideOf(user.getId());
        BattleState.Side enemy = state.opponentOf(user.getId());
        attachSide(me);
        attachSide(enemy);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("publicId", battle.getPublicId());
        body.put("status", battle.getStatus());
        body.put("practice", battle.isPractice());
        body.put("round", state.round);
        body.put("myTurn", "ACTIVE".equals(battle.getStatus()) && battle.getTurnUserId().equals(user.getId()));
        body.put("remainingMs", battles.remainingMs(battle));
        body.put("turnSeconds", CardRules.TURN_SECONDS);
        body.put("me", sideView(me, true));
        body.put("enemy", sideView(battles.hiddenSpells(enemy), false));
        body.put("myHero", me.hero());
        body.put("enemyHero", enemy.hero());
        body.put("log", state.log);
        body.put("events", state.events == null ? List.of() : state.events);
        body.put("eventSeq", state.eventSeq);
        body.put("phase", state.phase);
        body.put("attackerUserId", state.attackerUserId);
        body.put("pending", battles.visiblePending(state, user.getId()));
        body.put("lastClash", state.lastClash);
        body.put("formationUsed", state.formationUsed);
        body.put("surrenderedUserId", state.surrenderedUserId);
        body.put("chat", chatView(battles.chatOf(battle.getId())));
        body.put("error", error);
        body.put("drop", battles.dropView(user, battle));
        body.put("reward", null);
        return body;
    }

    private void attachSide(BattleState.Side side) {
        if (side == null) {
            return;
        }
        attachFighters(side.board);
        attachFighters(side.reserve);
        if (side.spellHand != null) {
            for (BattleState.SpellCard spell : side.spellHand) {
                spell.assetKey = WorldAssets.keyFromUrl(spell.imageUrl);
            }
        }
    }

    private void attachFighters(List<BattleState.Fighter> fighters) {
        if (fighters == null) {
            return;
        }
        for (BattleState.Fighter fighter : fighters) {
            fighter.assetKey = WorldAssets.keyFromUrl(fighter.imageUrl);
            fighter.woundedAssetKey = WorldAssets.keyFromUrl(fighter.woundedImageUrl);
            fighter.deadAssetKey = WorldAssets.keyFromUrl(fighter.deadImageUrl);
            fighter.idleSpriteKey = WorldAssets.keyFromUrl(fighter.idleSpriteUrl);
            fighter.attackSpriteKey = WorldAssets.keyFromUrl(fighter.attackSpriteUrl);
            fighter.castSpriteKey = WorldAssets.keyFromUrl(fighter.castSpriteUrl);
            if (fighter.skills != null) {
                for (BattleState.SkillView skill : fighter.skills) {
                    skill.assetKey = WorldAssets.keyFromUrl(skill.imageUrl);
                }
            }
        }
    }

    private Map<String, Object> sideView(BattleState.Side side, boolean own) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("userId", side.userId);
        view.put("username", side.username);
        view.put("board", side.board);
        view.put("reserve", side.reserve);
        view.put("reserveCount", side.reserve.size());
        view.put("spellHand", own ? side.spellHand : List.of());
        view.put("spellDeckCount", side.spellDeckCount);
        view.put("spellHandCount", side.spellHandCount);
        BattleState.Fighter hero = side.hero();
        view.put("mana", hero == null ? 0 : hero.mana);
        view.put("maxMana", hero == null ? 10 : hero.maxMana);
        return view;
    }

    private List<Map<String, Object>> chatView(List<CardBattleChat> rows) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (CardBattleChat row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("username", row.getUsername());
            item.put("body", row.getBody());
            list.add(item);
        }
        return list;
    }
}
