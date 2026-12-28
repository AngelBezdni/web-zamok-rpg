package ru.mvp.rpgsite.cards;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.UserAccount;
import ru.mvp.rpgsite.user.UserAccountRepository;

@Service
public class CardMatchService {

    private final CardGameService game;
    private final CardBattleService battles;
    private final PlayerCardRatingRepository ratings;
    private final CardMatchQueueRepository queue;
    private final CardBattleRepository battleRepo;
    private final UserAccountRepository users;
    private final TrainingOpponent training;
    private final SpellService spells;

    public CardMatchService(
            CardGameService game,
            CardBattleService battles,
            PlayerCardRatingRepository ratings,
            CardMatchQueueRepository queue,
            CardBattleRepository battleRepo,
            UserAccountRepository users,
            TrainingOpponent training,
            SpellService spells
    ) {
        this.game = game;
        this.battles = battles;
        this.ratings = ratings;
        this.queue = queue;
        this.battleRepo = battleRepo;
        this.users = users;
        this.training = training;
        this.spells = spells;
    }

    @Transactional
    public CardBattle startPractice(UserAccount user) {
        requireReady(user);
        queue.deleteById(user.getId());
        UserAccount bot = training.ensureReady();
        spells.ensureLoadout(bot.getId());
        if (!game.hasSavedDeck(bot.getId())) {
            throw new BusinessException("Тренировочный противник ещё не готов.");
        }
        return battles.startPractice(user.getId(), bot.getId());
    }

    @Transactional
    public List<Neighbor> neighbors(UserAccount user) {
        List<RankedPlayer> table = rankedReadyPlayers();
        int index = indexOf(table, user.getId());
        if (index < 0) {
            return List.of();
        }
        int from = Math.max(0, index - 50);
        int to = Math.min(table.size() - 1, index + 50);
        List<Neighbor> neighbors = new ArrayList<>();
        for (int i = from; i <= to; i++) {
            if (i == index) {
                continue;
            }
            RankedPlayer other = table.get(i);
            neighbors.add(new Neighbor(
                    other.userId(),
                    other.username(),
                    other.rating(),
                    i < index ? "выше" : "ниже",
                    Math.abs(i - index)
            ));
        }
        return neighbors;
    }

    @Transactional(readOnly = true)
    public List<Incoming> incoming(UserAccount user) {
        List<Incoming> rows = new ArrayList<>();
        for (CardMatchQueue item : queue.findByChallengeUserId(user.getId())) {
            UserAccount challenger = users.findById(item.getUserId()).orElse(null);
            if (challenger != null) {
                rows.add(new Incoming(challenger.getId(), challenger.getUsername()));
            }
        }
        return rows;
    }

    @Transactional
    public CardBattle findMatch(UserAccount user) {
        requireReady(user);
        CardBattle active = battleRepo.findActiveForUser(user.getId()).orElse(null);
        if (active != null) {
            return active;
        }
        List<Long> pool = neighbors(user).stream().map(Neighbor::userId).toList();
        for (CardMatchQueue waiting : queue.findAll()) {
            if (waiting.getUserId().equals(user.getId())) {
                continue;
            }
            if (waiting.getChallengeUserId() != null) {
                continue;
            }
            if (pool.contains(waiting.getUserId()) && battleRepo.findActiveForUser(waiting.getUserId()).isEmpty()) {
                queue.deleteById(waiting.getUserId());
                queue.deleteById(user.getId());
                return battles.start(user.getId(), waiting.getUserId());
            }
        }
        CardMatchQueue mine = queue.findById(user.getId()).orElseGet(CardMatchQueue::new);
        mine.setUserId(user.getId());
        mine.setQueuedAt(Instant.now());
        mine.setChallengeUserId(null);
        queue.save(mine);
        return null;
    }

    @Transactional
    public CardBattle challenge(UserAccount user, Long targetId) {
        requireReady(user);
        if (targetId.equals(user.getId())) {
            throw new BusinessException("Нельзя вызвать самого себя.");
        }
        boolean nearby = neighbors(user).stream().anyMatch(row -> row.userId().equals(targetId));
        if (!nearby) {
            throw new BusinessException("Этот игрок вне ближайших 50 сверху и 50 снизу.");
        }
        UserAccount target = users.findById(targetId)
                .orElseThrow(() -> new BusinessException("Соперник не найден."));
        requireReady(target);
        CardBattle incoming = acceptIfChallenged(user, targetId);
        if (incoming != null) {
            return incoming;
        }
        CardMatchQueue targetQueue = queue.findById(targetId).orElse(null);
        if (targetQueue != null && targetQueue.getChallengeUserId() == null
                && battleRepo.findActiveForUser(targetId).isEmpty()) {
            queue.deleteById(targetId);
            queue.deleteById(user.getId());
            return battles.start(user.getId(), targetId);
        }
        CardMatchQueue mine = queue.findById(user.getId()).orElseGet(CardMatchQueue::new);
        mine.setUserId(user.getId());
        mine.setQueuedAt(Instant.now());
        mine.setChallengeUserId(targetId);
        queue.save(mine);
        return null;
    }

    @Transactional
    public CardBattle accept(UserAccount user, Long challengerId) {
        requireReady(user);
        CardMatchQueue challenge = queue.findByUserIdAndChallengeUserId(challengerId, user.getId())
                .orElseThrow(() -> new BusinessException("Вызов уже неактуален."));
        UserAccount challenger = users.findById(challengerId)
                .orElseThrow(() -> new BusinessException("Соперник не найден."));
        requireReady(challenger);
        queue.deleteById(challengerId);
        queue.deleteById(user.getId());
        return battles.start(challengerId, user.getId());
    }

    @Transactional
    public void leaveQueue(UserAccount user) {
        queue.deleteById(user.getId());
    }

    @Transactional(readOnly = true)
    public boolean queued(Long userId) {
        return queue.findById(userId).isPresent();
    }

    private CardBattle acceptIfChallenged(UserAccount user, Long targetId) {
        return queue.findByUserIdAndChallengeUserId(targetId, user.getId())
                .map(item -> {
                    queue.deleteById(targetId);
                    queue.deleteById(user.getId());
                    return battles.start(targetId, user.getId());
                })
                .orElse(null);
    }

    private void requireReady(UserAccount user) {
        if (!game.hasAccess(user)) {
            throw new BusinessException("Сначала купите доступ к «Этому жестокому миру».");
        }
        spells.ensureLoadout(user.getId());
        if (!game.hasSavedDeck(user.getId())) {
            throw new BusinessException("Сначала сохраните колоду из 5 карт.");
        }
        if (spells.deck(user.getId()).size() > CardRules.SPELL_DECK_SIZE) {
            throw new BusinessException("С собой можно взять не больше 10 заклинаний.");
        }
        if (battleRepo.findActiveForUser(user.getId()).isPresent()) {
            throw new BusinessException("Сначала закончите текущий бой.");
        }
    }

    private List<RankedPlayer> rankedReadyPlayers() {
        List<RankedPlayer> table = new ArrayList<>();
        for (UserAccount account : users.findByCardGameAccessTrue()) {
            addReady(table, account);
        }
        for (UserAccount admin : users.findByRoleOrderByUsernameAsc("ADMIN")) {
            addReady(table, admin);
        }
        table.sort(Comparator.comparingInt(RankedPlayer::rating).reversed().thenComparing(RankedPlayer::username));
        return table;
    }

    private void addReady(List<RankedPlayer> table, UserAccount account) {
        if (table.stream().anyMatch(row -> row.userId().equals(account.getId()))) {
            return;
        }
        spells.ensureLoadout(account.getId());
        if (!game.hasSavedDeck(account.getId()) || training.isBot(account)) {
            return;
        }
        PlayerCardRating rating = ratings.findById(account.getId()).orElse(null);
        table.add(new RankedPlayer(
                account.getId(),
                account.getUsername(),
                rating == null ? 1000 : rating.getRating()
        ));
    }

    private static int indexOf(List<RankedPlayer> table, Long userId) {
        for (int i = 0; i < table.size(); i++) {
            if (table.get(i).userId().equals(userId)) {
                return i;
            }
        }
        return -1;
    }

    public record Neighbor(Long userId, String username, int rating, String side, int distance) {
    }

    public record Incoming(Long userId, String username) {
    }

    private record RankedPlayer(Long userId, String username, int rating) {
    }
}
