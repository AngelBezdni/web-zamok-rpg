package ru.mvp.rpgsite.admin;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.payment.PaymentOrder;
import ru.mvp.rpgsite.payment.PaymentOrderRepository;
import ru.mvp.rpgsite.payment.PaymentStatus;
import ru.mvp.rpgsite.payment.Product;
import ru.mvp.rpgsite.payment.ProductRepository;
import ru.mvp.rpgsite.payment.Subscription;
import ru.mvp.rpgsite.payment.SubscriptionRepository;
import ru.mvp.rpgsite.user.TelegramUsername;
import ru.mvp.rpgsite.user.UserAccount;
import ru.mvp.rpgsite.user.UserAccountRepository;

@Service
public class AdminService {

    private final UserAccountRepository users;
    private final PaymentOrderRepository orders;
    private final SubscriptionRepository subscriptions;
    private final ProductRepository products;

    public AdminService(
            UserAccountRepository users,
            PaymentOrderRepository orders,
            SubscriptionRepository subscriptions,
            ProductRepository products
    ) {
        this.users = users;
        this.orders = orders;
        this.subscriptions = subscriptions;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public Dashboard dashboard() {
        Map<Long, Subscription> byUser = new HashMap<>();
        for (Subscription subscription : subscriptions.findAllWithUser()) {
            byUser.put(subscription.getUser().getId(), subscription);
        }
        List<ClientRow> clients = new ArrayList<>();
        for (UserAccount user : users.findAllByOrderByCreatedAtDesc()) {
            if ("Тренировка".equalsIgnoreCase(user.getUsername())) {
                continue;
            }
            Subscription subscription = byUser.get(user.getId());
            clients.add(new ClientRow(
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.isEmailVerified(),
                    TelegramUsername.display(user.getTelegramUsername()),
                    user.getTelegramId(),
                    user.getRole(),
                    user.isCanAssignAdmins(),
                    user.getCreatedAt(),
                    subscription != null && subscription.isActive(),
                    subscription == null ? null : subscription.getStatus(),
                    subscription == null ? null : subscription.getStartsAt(),
                    subscription == null ? null : subscription.getPurchasedAt(),
                    subscription == null ? null : subscription.getExpiresAt(),
                    user.getTurnsBalance(),
                    user.isCardGameAccess()
            ));
        }
        return new Dashboard(
                users.count(),
                users.countByRole("USER"),
                users.countByRole("ADMIN"),
                users.countByCanAssignAdminsTrue(),
                subscriptions.countActive(Instant.now()),
                orders.count(),
                orders.countByStatus(PaymentStatus.PAID),
                orders.countByStatus(PaymentStatus.PENDING),
                orders.countByStatus(PaymentStatus.CANCELLED),
                orders.sumPaidRub(),
                clients,
                orders.findAllWithUserAndProduct(),
                products.findByActiveTrueOrderBySortOrderAsc(),
                users.findByRoleOrderByUsernameAsc("ADMIN")
        );
    }

    @Transactional(readOnly = true)
    public UserAccount requireActor(String username) {
        return users.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new BusinessException("Аккаунт не найден."));
    }

    @Transactional
    public void grantAdmin(String actorUsername, String targetUsername) {
        UserAccount actor = requireAssigner(actorUsername);
        UserAccount target = users.findByUsernameIgnoreCase(targetUsername == null ? "" : targetUsername.trim())
                .orElseThrow(() -> new BusinessException("Пользователь с таким логином не найден."));
        if (target.getId().equals(actor.getId()) || target.isAdmin()) {
            throw new BusinessException("Этот пользователь уже администратор.");
        }
        target.setRole("ADMIN");
        users.save(target);
    }

    @Transactional
    public void revokeAdmin(String actorUsername, Long targetId) {
        requireAssigner(actorUsername);
        UserAccount target = users.findById(targetId)
                .orElseThrow(() -> new BusinessException("Пользователь не найден."));
        if (!target.isAdmin()) {
            throw new BusinessException("Этот пользователь не администратор.");
        }
        if (target.isCanAssignAdmins() && users.countByCanAssignAdminsTrue() <= 1) {
            throw new BusinessException("Нельзя снять последнего администратора, который назначает других админов.");
        }
        target.setRole("USER");
        target.setCanAssignAdmins(false);
        users.save(target);
    }

    @Transactional
    public void updatePrice(String actorUsername, String productCode, int priceRub) {
        UserAccount actor = requireActor(actorUsername);
        if (!actor.isAdmin()) {
            throw new BusinessException("Менять цены может только администратор.");
        }
        if (priceRub < 1 || priceRub > 1_000_000) {
            throw new BusinessException("Цена должна быть от 1 до 1 000 000 ₽.");
        }
        Product product = products.findByCodeAndActiveTrue(productCode)
                .orElseThrow(() -> new BusinessException("Тариф не найден."));
        product.setPriceRub(priceRub);
        products.save(product);
    }

    private UserAccount requireAssigner(String actorUsername) {
        UserAccount actor = requireActor(actorUsername);
        if (!actor.isAdmin() || !actor.isCanAssignAdmins()) {
            throw new BusinessException("Назначать администраторов может только главный администратор.");
        }
        return actor;
    }

    public record ClientRow(
            Long id,
            String username,
            String email,
            boolean emailVerified,
            String telegramUsername,
            Long telegramId,
            String role,
            boolean canAssignAdmins,
            Instant createdAt,
            boolean subscriptionActive,
            String subscriptionStatus,
            Instant subscriptionStartsAt,
            Instant subscriptionPurchasedAt,
            Instant subscriptionExpiresAt,
            int turnsBalance,
            boolean cardGameAccess
    ) {
    }

    public record Dashboard(
            long totalUsers,
            long clients,
            long admins,
            long assigners,
            long activeSubscriptions,
            long ordersTotal,
            long ordersPaid,
            long ordersPending,
            long ordersCancelled,
            long paidRub,
            List<ClientRow> users,
            List<PaymentOrder> orders,
            List<Product> products,
            List<UserAccount> adminUsers
    ) {
    }
}
