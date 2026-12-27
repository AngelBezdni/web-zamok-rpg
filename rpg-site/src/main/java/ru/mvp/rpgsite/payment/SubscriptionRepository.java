package ru.mvp.rpgsite.payment;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByUserId(Long userId);

    @Query("select s from Subscription s join fetch s.user")
    List<Subscription> findAllWithUser();

    @Query("select count(s) from Subscription s where s.status = 'ACTIVE' and s.expiresAt > :now")
    long countActive(@Param("now") Instant now);
}
