package ru.mvp.rpgsite.world;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AppPendingRegistrationRepository extends JpaRepository<AppPendingRegistration, String> {
}
