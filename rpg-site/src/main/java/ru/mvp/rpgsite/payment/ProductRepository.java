package ru.mvp.rpgsite.payment;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrueOrderBySortOrderAsc();

    List<Product> findByActiveTrueAndSubscriptionTrueOrderBySortOrderAsc();

    List<Product> findByActiveTrueAndSubscriptionFalseOrderBySortOrderAsc();

    Optional<Product> findByCodeAndActiveTrue(String code);

    Optional<Product> findByCode(String code);
}
