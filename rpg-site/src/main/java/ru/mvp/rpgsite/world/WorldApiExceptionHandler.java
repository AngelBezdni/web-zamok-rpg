package ru.mvp.rpgsite.world;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.mvp.rpgsite.common.BusinessException;

@RestControllerAdvice(basePackages = "ru.mvp.rpgsite.world")
public class WorldApiExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> business(BusinessException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = ex.getMessage() == null ? "" : ex.getMessage();
        if (message.contains("логин или пароль") || message.contains("Сессия приложения") || message.contains("Войдите")) {
            status = HttpStatus.UNAUTHORIZED;
        } else if (message.contains("купите доступ")) {
            status = HttpStatus.FORBIDDEN;
        }
        return ResponseEntity.status(status).body(Map.of("error", message));
    }

    @ExceptionHandler(WorldForbiddenException.class)
    public ResponseEntity<Map<String, Object>> forbidden(WorldForbiddenException ex) {
        String message = ex.getMessage() == null ? "" : ex.getMessage();
        HttpStatus status = message.contains("Нужно войти") ? HttpStatus.UNAUTHORIZED : HttpStatus.FORBIDDEN;
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}
