package ru.mvp.rpgsite.user;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    @Query("select u from UserAccount u where lower(u.username) = lower(:username)")
    Optional<UserAccount> findByUsernameIgnoreCase(@Param("username") String username);

    @Query("select case when count(u) > 0 then true else false end from UserAccount u where lower(u.username) = lower(:username)")
    boolean existsByUsernameIgnoreCase(@Param("username") String username);

    @Query("select u from UserAccount u where lower(u.email) = lower(:email)")
    Optional<UserAccount> findByEmailIgnoreCase(@Param("email") String email);

    @Query("select case when count(u) > 0 then true else false end from UserAccount u where lower(u.email) = lower(:email)")
    boolean existsByEmailIgnoreCase(@Param("email") String email);

    Optional<UserAccount> findByTelegramId(Long telegramId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserAccount u where u.id = :id")
    Optional<UserAccount> findByIdForUpdate(@Param("id") Long id);

    boolean existsByTelegramId(Long telegramId);

    @Query("select u from UserAccount u where lower(u.telegramUsername) = lower(:telegramUsername)")
    Optional<UserAccount> findByTelegramUsernameIgnoreCase(@Param("telegramUsername") String telegramUsername);

    @Query("select case when count(u) > 0 then true else false end from UserAccount u where lower(u.telegramUsername) = lower(:telegramUsername)")
    boolean existsByTelegramUsernameIgnoreCase(@Param("telegramUsername") String telegramUsername);

    List<UserAccount> findAllByOrderByCreatedAtDesc();

    long countByRole(String role);

    long countByCanAssignAdminsTrue();

    List<UserAccount> findByRoleOrderByUsernameAsc(String role);

    List<UserAccount> findByCardGameAccessTrue();
}
