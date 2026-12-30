package ru.mvp.rpgsite.world;

public interface AppTokenRevoker {
    void revokeAll(Long userId);
}
