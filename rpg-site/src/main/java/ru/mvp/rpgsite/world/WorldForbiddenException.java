package ru.mvp.rpgsite.world;

public class WorldForbiddenException extends RuntimeException {
    public WorldForbiddenException(String message) {
        super(message);
    }
}
