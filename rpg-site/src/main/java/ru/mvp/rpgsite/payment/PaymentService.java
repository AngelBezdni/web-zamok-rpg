package ru.mvp.rpgsite.payment;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.config.AppProperties;
import ru.mvp.rpgsite.payment.alfa.AlfaBankClient;
import ru.mvp.rpgsite.payment.alfa.AlfaCallbackChecksum;
import ru.mvp.rpgsite.cards.CardGameService;
import ru.mvp.rpgsite.user.UserAccount;
import ru.mvp.rpgsite.user.UserAccountRepository;

@Service
public class PaymentService {

    private final ProductRepository products;
    private final PaymentOrderRepository orders;
    private final SubscriptionService subscriptions;
    private final TurnService turns;
    private final AlfaBankClient alfa;
    private final AppProperties properties;
    private final CardGameService cardGame;
    private final UserAccountRepository users;

    public PaymentService(
            ProductRepository products,
            PaymentOrderRepository orders,
            SubscriptionService subscriptions,
            TurnService turns,
            AlfaBankClient alfa,
            AppProperties properties,
            CardGameService cardGame,
            UserAccountRepository users
    ) {
        this.products = products;
        this.orders = orders;
        this.subscriptions = subscriptions;
        this.turns = turns;
        this.alfa = alfa;
        this.properties = properties;
        this.cardGame = cardGame;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<Product> catalog() {
        return products.findByActiveTrueOrderBySortOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<Product> subscriptionCatalog() {
        return products.findByActiveTrueAndSubscriptionTrueOrderBySortOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<Product> turnPackCatalog() {
        return products.findByActiveTrueAndSubscriptionFalseAndTurnsGrantedGreaterThanOrderBySortOrderAsc(0);
    }

    @Transactional(readOnly = true)
    public List<Product> cardGameCatalog() {
        return products.findByActiveTrueAndGrantsCardAccessTrueOrderBySortOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<PaymentOrder> history(Long userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public PaymentOrder createOrder(UserAccount user, String productCode) {
        Product product = products.findByCodeAndActiveTrue(productCode)
                .orElseThrow(() -> new BusinessException("Товар недоступен."));
        if (product.isGrantsCardAccess() && user.isCardGameAccess()) {
            throw new BusinessException("Доступ к «Этому жестокому миру» уже куплен. Повторно платить не нужно.");
        }
        PaymentOrder order = new PaymentOrder();
        order.setPublicId(UUID.randomUUID().toString());
        order.setUser(user);
        order.setProduct(product);
        order.setAmountRub(product.getPriceRub());
        order.setStatus(PaymentStatus.PENDING);
        order.setProvider("ALFA");
        return orders.save(order);
    }

    @Transactional(readOnly = true)
    public PaymentOrder requireOwnOrder(UserAccount user, String publicId) {
        return orders.findByPublicIdAndUserId(publicId, user.getId())
                .orElseThrow(() -> new BusinessException("Заказ не найден."));
    }

    @Transactional
    public String startCardPayment(UserAccount user, String publicId) {
        PaymentOrder order = requireOwnOrder(user, publicId);
        if (order.getStatus() == PaymentStatus.PAID) {
            throw new BusinessException("Этот заказ уже оплачен.");
        }
        if (order.getStatus() != PaymentStatus.PENDING) {
            throw new BusinessException("Этот заказ нельзя оплатить.");
        }
        if (order.getPaymentUrl() != null && order.getProviderPaymentId() != null) {
            return order.getPaymentUrl();
        }
        if (!alfa.isConfigured()) {
            if (properties.getPayments().isSandbox()) {
                return null;
            }
            throw new BusinessException("Эквайринг Альфа-Банка не настроен. Укажите логин и пароль или токен в .env.");
        }
        Map<String, Object> response = alfa.register(
                order.getPublicId(),
                order.getAmountRub() * 100,
                order.getProduct().getTitle(),
                user.getEmail()
        );
        Object gatewayOrderId = response.get("orderId");
        Object formUrl = response.get("formUrl");
        if (gatewayOrderId == null || formUrl == null) {
            throw new BusinessException("Альфа-Банк не вернул ссылку на платёжную форму.");
        }
        order.setProviderPaymentId(String.valueOf(gatewayOrderId));
        order.setPaymentUrl(String.valueOf(formUrl));
        orders.save(order);
        return order.getPaymentUrl();
    }

    @Transactional
    public PaymentOrder refreshFromBank(String publicId) {
        PaymentOrder order = orders.findByPublicId(publicId)
                .orElseThrow(() -> new BusinessException("Заказ не найден."));
        if (order.getStatus() == PaymentStatus.PAID || !alfa.isConfigured()) {
            return order;
        }
        if (order.getProviderPaymentId() == null && order.getPaymentUrl() == null) {
            return order;
        }
        Map<String, Object> state = alfa.getOrderStatus(order.getProviderPaymentId(), order.getPublicId());
        applyAlfaStatus(order, state);
        return order;
    }

    public PaymentOrder requireByPublicId(String publicId) {
        return orders.findByPublicId(publicId)
                .orElseThrow(() -> new BusinessException("Заказ не найден."));
    }

    @Transactional
    public void handleAlfaNotification(Map<String, String> params) {
        String secret = properties.getPayments().getAlfa().getCallbackSecret();
        String checksum = params.get("checksum");
        if (secret != null && !secret.isBlank()) {
            if (!AlfaCallbackChecksum.matches(params, secret, checksum)) {
                throw new BusinessException("Неверная контрольная сумма уведомления Альфа-Банка.");
            }
        }
        String orderNumber = params.get("orderNumber");
        String mdOrder = params.get("mdOrder");
        PaymentOrder order = null;
        if (orderNumber != null && !orderNumber.isBlank()) {
            order = orders.findByPublicId(orderNumber).orElse(null);
        }
        if (order == null && mdOrder != null && !mdOrder.isBlank()) {
            order = orders.findByProviderPaymentId(mdOrder).orElse(null);
        }
        if (order == null) {
            throw new BusinessException("Заказ не найден.");
        }
        if (!alfa.isConfigured()) {
            throw new BusinessException("Эквайринг Альфа-Банка не настроен.");
        }
        Map<String, Object> state = alfa.getOrderStatus(
                mdOrder != null && !mdOrder.isBlank() ? mdOrder : order.getProviderPaymentId(),
                order.getPublicId()
        );
        applyAlfaStatus(order, state);
    }

    @Transactional
    public PaymentOrder sandboxPay(UserAccount user, String publicId) {
        if (!properties.getPayments().isSandbox() || alfa.isConfigured()) {
            throw new BusinessException("Тестовая оплата доступна только пока эквайринг Альфа-Банка не подключён.");
        }
        PaymentOrder order = requireOwnOrder(user, publicId);
        return markPaid(order, "sandbox-" + order.getPublicId(), null);
    }

    public String sitePayLink(UserAccount user) {
        String telegram = user.getTelegramUsername() == null ? "" : user.getTelegramUsername();
        return properties.getPublicUrl() + "/pay?telegram=@" + telegram;
    }

    public String resolvePublicId(String order, String orderId) {
        if (order != null && !order.isBlank()) {
            return order;
        }
        if (orderId != null && !orderId.isBlank()) {
            if (orders.findByPublicId(orderId).isPresent()) {
                return orderId;
            }
            return orders.findByProviderPaymentId(orderId)
                    .map(PaymentOrder::getPublicId)
                    .orElse(orderId);
        }
        throw new BusinessException("Не указан номер заказа.");
    }

    private void applyAlfaStatus(PaymentOrder order, Map<String, Object> payload) {
        Object gatewayOrderId = payload.get("orderId");
        if (gatewayOrderId == null) {
            Object attributes = payload.get("attributes");
            if (attributes instanceof Iterable<?> items) {
                for (Object item : items) {
                    if (item instanceof Map<?, ?> map && "mdOrder".equals(String.valueOf(map.get("name")))) {
                        gatewayOrderId = map.get("value");
                    }
                }
            }
        }
        if (gatewayOrderId != null) {
            order.setProviderPaymentId(String.valueOf(gatewayOrderId));
        }
        String pan = maskedPan(payload);
        if (pan != null) {
            String digits = pan.replaceAll("\\D", "");
            if (digits.length() >= 4) {
                order.setCardLast4(digits.substring(digits.length() - 4));
            }
        }
        Object amount = payload.get("amount");
        if (amount != null && order.getAmountRub() * 100 != Integer.parseInt(String.valueOf(amount))) {
            throw new BusinessException("Сумма платежа Альфа-Банка не совпадает с заказом.");
        }
        int orderStatus = parseStatus(payload.get("orderStatus"));
        if (orderStatus == 2) {
            markPaid(order, order.getProviderPaymentId(), order.getCardLast4());
        } else if (orderStatus == 3 || orderStatus == 6) {
            if (order.getStatus() == PaymentStatus.PENDING) {
                order.setStatus(PaymentStatus.CANCELLED);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static String maskedPan(Map<String, Object> payload) {
        Object card = payload.get("cardAuthInfo");
        if (card instanceof Map<?, ?> map) {
            Object masked = map.get("maskedPan");
            if (masked == null) {
                masked = map.get("pan");
            }
            return masked == null ? null : String.valueOf(masked);
        }
        return null;
    }

    private static int parseStatus(Object value) {
        if (value == null) {
            return -1;
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private PaymentOrder markPaid(PaymentOrder order, String providerPaymentId, String cardLast4) {
        if (order.getStatus() == PaymentStatus.PAID) {
            return order;
        }
        if (order.getStatus() != PaymentStatus.PENDING) {
            throw new BusinessException("Этот заказ нельзя оплатить.");
        }
        if (providerPaymentId != null) {
            orders.findByProviderPaymentId(providerPaymentId).ifPresent(existing -> {
                if (!existing.getPublicId().equals(order.getPublicId())) {
                    throw new BusinessException("Этот платёж Альфа-Банка уже учтён в другом заказе.");
                }
            });
            order.setProviderPaymentId(providerPaymentId);
        }
        if (cardLast4 != null) {
            order.setCardLast4(cardLast4);
        }
        Instant paidAt = Instant.now();
        order.setStatus(PaymentStatus.PAID);
        order.setPaidAt(paidAt);
        if (order.getProduct().isSubscription()) {
            Subscription subscription = subscriptions.activate(
                    order.getUser(),
                    Math.max(order.getProduct().getDurationDays(), 1),
                    paidAt
            );
            order.setSubscriptionStartsAt(subscription.getStartsAt());
            order.setSubscriptionExpiresAt(subscription.getExpiresAt());
        }
        if (!order.getProduct().isSubscription() && order.getProduct().getTurnsGranted() > 0) {
            int balanceAfter = turns.grant(order.getUser(), order.getProduct().getTurnsGranted());
            order.setTurnsAdded(order.getProduct().getTurnsGranted());
            order.setTurnsBalanceAfter(balanceAfter);
        }
        if (order.getProduct().isGrantsCardAccess()) {
            UserAccount buyer = users.findByIdForUpdate(order.getUser().getId())
                    .orElse(order.getUser());
            cardGame.grantAccess(buyer);
        }
        return orders.save(order);
    }
}
