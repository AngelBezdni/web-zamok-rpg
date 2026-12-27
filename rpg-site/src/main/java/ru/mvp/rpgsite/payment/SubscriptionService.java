package ru.mvp.rpgsite.payment;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.user.UserAccount;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptions;

    public SubscriptionService(SubscriptionRepository subscriptions) {
        this.subscriptions = subscriptions;
    }

    @Transactional(readOnly = true)
    public Optional<Subscription> findByUser(Long userId) {
        return subscriptions.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public boolean isActive(Long userId) {
        return subscriptions.findByUserId(userId).map(Subscription::isActive).orElse(false);
    }

    @Transactional
    public Subscription activate(UserAccount user, int durationDays, Instant purchasedAt) {
        Instant paidAt = purchasedAt == null ? Instant.now() : purchasedAt;
        Subscription subscription = subscriptions.findByUserId(user.getId()).orElseGet(Subscription::new);
        boolean renewing = subscription.isActive();
        Instant startFrom = renewing ? subscription.getExpiresAt() : paidAt;
        if (!renewing || subscription.getStartsAt() == null) {
            subscription.setStartsAt(paidAt);
        }
        subscription.setUser(user);
        subscription.setStatus("ACTIVE");
        subscription.setPurchasedAt(paidAt);
        subscription.setExpiresAt(startFrom.plus(durationDays, ChronoUnit.DAYS));
        return subscriptions.save(subscription);
    }
}
