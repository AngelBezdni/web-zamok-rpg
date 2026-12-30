package ru.mvp.rpgsite.world;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mvp.rpgsite.cards.CardBattle;
import ru.mvp.rpgsite.cards.CardBattleService;
import ru.mvp.rpgsite.user.UserAccount;

@RestController
@RequestMapping("/api/v1/world/battles")
public class WorldBattleController {

    private final WorldUsers users;
    private final CardBattleService battles;
    private final BattleSnapshotService snapshots;

    public WorldBattleController(WorldUsers users, CardBattleService battles, BattleSnapshotService snapshots) {
        this.users = users;
        this.battles = battles;
        this.snapshots = snapshots;
    }

    @GetMapping("/{publicId:[0-9a-fA-F-]{36}}")
    public Map<String, Object> state(Principal principal, @PathVariable String publicId) {
        UserAccount user = users.requireGame(principal);
        return snapshots.snapshot(user, battles.sync(user, publicId), null);
    }

    @PostMapping("/{publicId:[0-9a-fA-F-]{36}}/play")
    public Map<String, Object> play(Principal principal, @PathVariable String publicId, @RequestBody PlayRequest body) {
        UserAccount user = users.requireGame(principal);
        CardBattle battle = battles.act(
                user, publicId, body.actorSlot(), body.action(), body.skillSlot(), body.targetSide(), body.targetSlot());
        return snapshots.snapshot(user, battle, null);
    }

    @PostMapping("/{publicId:[0-9a-fA-F-]{36}}/spell")
    public Map<String, Object> spell(Principal principal, @PathVariable String publicId, @RequestBody SpellPlayRequest body) {
        UserAccount user = users.requireGame(principal);
        CardBattle battle = battles.playSpell(user, publicId, body.handIndex(), body.targetSide(), body.targetSlot());
        return snapshots.snapshot(user, battle, null);
    }

    @PostMapping("/{publicId:[0-9a-fA-F-]{36}}/defend")
    public Map<String, Object> defend(Principal principal, @PathVariable String publicId, @RequestBody DefendRequest body) {
        UserAccount user = users.requireGame(principal);
        CardBattle battle = battles.defend(
                user,
                publicId,
                body.action(),
                body.actorSlot(),
                body.skillSlot(),
                body.spellHandIndex(),
                body.targetSide() == null ? "ALLY" : body.targetSide(),
                body.targetSlot()
        );
        return snapshots.snapshot(user, battle, null);
    }

    @PostMapping("/{publicId:[0-9a-fA-F-]{36}}/roll")
    public Map<String, Object> roll(Principal principal, @PathVariable String publicId) {
        UserAccount user = users.requireGame(principal);
        return snapshots.snapshot(user, battles.roll(user, publicId), null);
    }

    @PostMapping("/{publicId:[0-9a-fA-F-]{36}}/formation")
    public Map<String, Object> formation(
            Principal principal,
            @PathVariable String publicId,
            @RequestBody FormationRequest body
    ) {
        UserAccount user = users.requireGame(principal);
        return snapshots.snapshot(user, battles.rearrange(user, publicId, body.slotA(), body.slotB()), null);
    }

    @PostMapping("/{publicId:[0-9a-fA-F-]{36}}/pursuit")
    public Map<String, Object> pursuit(Principal principal, @PathVariable String publicId, @RequestBody PursuitRequest body) {
        UserAccount user = users.requireGame(principal);
        return snapshots.snapshot(user, battles.pursue(user, publicId, body.choice()), null);
    }

    @PostMapping("/{publicId:[0-9a-fA-F-]{36}}/give-up")
    public Map<String, Object> giveUp(Principal principal, @PathVariable String publicId) {
        UserAccount user = users.requireGame(principal);
        return snapshots.snapshot(user, battles.surrender(user, publicId), null);
    }

    @PostMapping("/{publicId:[0-9a-fA-F-]{36}}/chat")
    public Map<String, Object> chat(Principal principal, @PathVariable String publicId, @RequestBody ChatRequest body) {
        UserAccount user = users.requireGame(principal);
        battles.say(user, publicId, body.body());
        return snapshots.snapshot(user, battles.sync(user, publicId), null);
    }

    @GetMapping("/{publicId:[0-9a-fA-F-]{36}}/drop")
    public Map<String, Object> drop(Principal principal, @PathVariable String publicId) {
        UserAccount user = users.requireGame(principal);
        CardBattle battle = battles.sync(user, publicId);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("drop", battles.dropView(user, battle));
        body.put("winner", battle.getWinnerId() != null && battle.getWinnerId().equals(user.getId()));
        body.put("status", battle.getStatus());
        return body;
    }

    @PostMapping("/{publicId:[0-9a-fA-F-]{36}}/pick")
    public Map<String, Object> pick(Principal principal, @PathVariable String publicId, @RequestBody SlotRequest body) {
        UserAccount user = users.requireGame(principal);
        return Map.of("drop", battles.pickDrop(user, publicId, body.slot()));
    }

    @PostMapping("/{publicId:[0-9a-fA-F-]{36}}/convert")
    public Map<String, Object> convert(Principal principal, @PathVariable String publicId) {
        UserAccount user = users.requireGame(principal);
        return Map.of("drop", battles.convertDrop(user, publicId));
    }

    public record PlayRequest(int actorSlot, String action, int skillSlot, String targetSide, int targetSlot) {
    }

    public record SpellPlayRequest(int handIndex, String targetSide, int targetSlot) {
    }

    public record DefendRequest(
            String action,
            int actorSlot,
            int skillSlot,
            Integer spellHandIndex,
            String targetSide,
            int targetSlot
    ) {
    }

    public record FormationRequest(int slotA, int slotB) {
    }

    public record PursuitRequest(String choice) {
    }

    public record ChatRequest(String body) {
    }

    public record SlotRequest(int slot) {
    }
}
