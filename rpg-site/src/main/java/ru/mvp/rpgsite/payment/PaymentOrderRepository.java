package ru.mvp.rpgsite.payment;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

    List<PaymentOrder> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<PaymentOrder> findByPublicId(String publicId);

    Optional<PaymentOrder> findByPublicIdAndUserId(String publicId, Long userId);

    Optional<PaymentOrder> findByProviderPaymentId(String providerPaymentId);

    @Query("select o from PaymentOrder o join fetch o.user join fetch o.product order by o.createdAt desc")
    List<PaymentOrder> findAllWithUserAndProduct();

    long countByStatus(PaymentStatus status);

    @Query("select coalesce(sum(o.amountRub), 0) from PaymentOrder o where o.status = ru.mvp.rpgsite.payment.PaymentStatus.PAID")
    long sumPaidRub();
}
