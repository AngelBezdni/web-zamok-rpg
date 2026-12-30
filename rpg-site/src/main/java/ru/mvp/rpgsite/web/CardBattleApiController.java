package ru.mvp.rpgsite.web;

import java.security.Principal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mvp.rpgsite.cards.BattleState;
import ru.mvp.rpgsite.cards.CardBattle;
import ru.mvp.rpgsite.cards.CardBattleChat;
import ru.mvp.rpgsite.cards.CardBattleRepository;
import ru.mvp.rpgsite.cards.CardBattleService;
import ru.mvp.rpgsite.cards.CardGameService;
import ru.mvp.rpgsite.cards.CardMatchService;
import ru.mvp.rpgsite.cards.CardRules;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.UserAccount;

@RestController
public class CardBattleApiController {

    private final CardGameService game;
    private final CardMatchService matches;
    private final CardBattleService battles;
    private final CardBattleRepository battleRepo;

    public CardBattleApiController(
            CardGameService game,
            CardMatchService matches,
            CardBattleService battles,
            CardBattleRepository battleRepo
    ) {
        this.game = game;
        this.matches = matches;
        this.battles = battles;
        this.battleRepo = battleRepo;
    }

    @GetMapping("/cards/battle/lobby-state")
    public ResponseEntity<Map<String, Object>> lobby(Principal principal) {
        try {
            UserAccount user = requireAccess(principal);
            CardBattle active = battleRepo.findActiveForUser(user.getId()).orElse(null);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("activePublicId", active == null ? null : active.getPublicId());
            body.put("queued", matches.queued(user.getId()));
            body.put("incoming", matches.incoming(user).size());
            return ResponseEntity.ok(body);
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    @GetMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/state")
    public ResponseEntity<Map<String, Object>> state(Principal principal, @PathVariable String publicId) {
        try {
            UserAccount user = requireAccess(principal);
            return ResponseEntity.ok(snapshot(user, battles.sync(user, publicId), null));
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/play")
    public ResponseEntity<Map<String, Object>> play(
            Principal principal,
            @PathVariable String publicId,
            @RequestParam int actorSlot,
            @RequestParam String action,
            @RequestParam int skillSlot,
            @RequestParam String targetSide,
            @RequestParam int targetSlot
    ) {
        try {
            UserAccount user = requireAccess(principal);
            CardBattle battle = battles.act(user, publicId, actorSlot, action, skillSlot, targetSide, targetSlot);
            return ResponseEntity.ok(snapshot(user, battle, null));
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/spell")
    public ResponseEntity<Map<String, Object>> spell(
            Principal principal,
            @PathVariable String publicId,
            @RequestParam int handIndex,
            @RequestParam String targetSide,
            @RequestParam int targetSlot
    ) {
        try {
            UserAccount user = requireAccess(principal);
            CardBattle battle = battles.playSpell(user, publicId, handIndex, targetSide, targetSlot);
            return ResponseEntity.ok(snapshot(user, battle, null));
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/defend")
    public ResponseEntity<Map<String, Object>> defend(
            Principal principal,
            @PathVariable String publicId,
            @RequestParam String action,
            @RequestParam(defaultValue = "0") int actorSlot,
            @RequestParam(defaultValue = "0") int skillSlot,
            @RequestParam(required = false) Integer spellHandIndex,
            @RequestParam(defaultValue = "ALLY") String targetSide,
            @RequestParam(defaultValue = "0") int targetSlot
    ) {
        try {
            UserAccount user = requireAccess(principal);
            CardBattle battle = battles.defend(user, publicId, action, actorSlot, skillSlot, spellHandIndex, targetSide, targetSlot);
            return ResponseEntity.ok(snapshot(user, battle, null));
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/roll")
    public ResponseEntity<Map<String, Object>> roll(Principal principal, @PathVariable String publicId) {
        try {
            UserAccount user = requireAccess(principal);
            CardBattle battle = battles.roll(user, publicId);
            return ResponseEntity.ok(snapshot(user, battle, null));
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/formation")
    public ResponseEntity<Map<String, Object>> formation(
            Principal principal,
            @PathVariable String publicId,
            @RequestParam int slotA,
            @RequestParam int slotB
    ) {
        try {
            UserAccount user = requireAccess(principal);
            CardBattle battle = battles.rearrange(user, publicId, slotA, slotB);
            return ResponseEntity.ok(snapshot(user, battle, null));
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/pursuit")
    public ResponseEntity<Map<String, Object>> pursuit(
            Principal principal,
            @PathVariable String publicId,
            @RequestParam String choice
    ) {
        try {
            UserAccount user = requireAccess(principal);
            CardBattle battle = battles.pursue(user, publicId, choice);
            return ResponseEntity.ok(snapshot(user, battle, null));
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/give-up")
    public ResponseEntity<Map<String, Object>> giveUp(Principal principal, @PathVariable String publicId) {
        try {
            UserAccount user = requireAccess(principal);
            return ResponseEntity.ok(snapshot(user, battles.surrender(user, publicId), null));
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/chat")
    public ResponseEntity<Map<String, Object>> chat(
            Principal principal,
            @PathVariable String publicId,
            @RequestParam String body
    ) {
        try {
            UserAccount user = requireAccess(principal);
            battles.say(user, publicId, body);
            return ResponseEntity.ok(snapshot(user, battles.sync(user, publicId), null));
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    private Map<String, Object> snapshot(UserAccount user, CardBattle battle, String error) {
        BattleState state = battles.read(battle);
        BattleState.Side me = state.sideOf(user.getId());
        BattleState.Side enemy = state.opponentOf(user.getId());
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

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/pick")
    public ResponseEntity<Map<String, Object>> pick(
            Principal principal,
            @PathVariable String publicId,
            @RequestParam int slot
    ) {
        try {
            UserAccount user = requireAccess(principal);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("drop", battles.pickDrop(user, publicId, slot));
            return ResponseEntity.ok(body);
        } catch (BusinessException ex) {
            return error(ex);
        }
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/convert")
    public ResponseEntity<Map<String, Object>> convert(
            Principal principal,
            @PathVariable String publicId
    ) {
        try {
            UserAccount user = requireAccess(principal);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("drop", battles.convertDrop(user, publicId));
            return ResponseEntity.ok(body);
        } catch (BusinessException ex) {
            return error(ex);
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

    private ResponseEntity<Map<String, Object>> error(BusinessException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(body);
    }

    private UserAccount requireAccess(Principal principal) {
        UserAccount user = game.requireUser(principal.getName());
        if (!game.hasAccess(user)) {
            throw new BusinessException("Сначала купите доступ к «Этому жестокому миру».");
        }
        return user;
    }
}
