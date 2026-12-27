package ru.mvp.rpgsite.payment.alfa;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;
import org.springframework.stereotype.Component;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.config.AppProperties;

@Component
public class AlfaBankClient {

    private final AppProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public AlfaBankClient(AppProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public boolean isConfigured() {
        AppProperties.Alfa alfa = properties.getPayments().getAlfa();
        boolean token = notBlank(alfa.getToken());
        boolean login = notBlank(alfa.getUsername()) && notBlank(alfa.getPassword());
        return notBlank(alfa.getApiUrl()) && (token || login);
    }

    public Map<String, Object> register(String orderNumber, int amountKopecks, String description, String email) {
        Map<String, String> payload = auth();
        payload.put("orderNumber", orderNumber);
        payload.put("amount", String.valueOf(amountKopecks));
        payload.put("currency", "643");
        payload.put("returnUrl", properties.getPublicUrl() + "/pay/success?order=" + orderNumber);
        payload.put("failUrl", properties.getPublicUrl() + "/pay/fail?order=" + orderNumber);
        payload.put("dynamicCallbackUrl", properties.getPublicUrl() + "/api/payments/alfa/notify");
        payload.put("description", sanitizeDescription(description));
        if (email != null && !email.isBlank()) {
            payload.put("email", email);
        }
        return post("/register.do", payload);
    }

    public Map<String, Object> getOrderStatus(String gatewayOrderId, String merchantOrderNumber) {
        Map<String, String> payload = auth();
        if (notBlank(gatewayOrderId)) {
            payload.put("orderId", gatewayOrderId);
        } else {
            payload.put("orderNumber", merchantOrderNumber);
        }
        return post("/getOrderStatusExtended.do", payload);
    }

    private Map<String, String> auth() {
        AppProperties.Alfa alfa = properties.getPayments().getAlfa();
        Map<String, String> payload = new LinkedHashMap<>();
        if (notBlank(alfa.getToken())) {
            payload.put("token", alfa.getToken());
        } else {
            payload.put("userName", alfa.getUsername());
            payload.put("password", alfa.getPassword());
        }
        return payload;
    }

    private Map<String, Object> post(String path, Map<String, String> payload) {
        if (!isConfigured()) {
            throw new BusinessException("Эквайринг Альфа-Банка не настроен. Укажите логин и пароль или токен в .env.");
        }
        try {
            String base = properties.getPayments().getAlfa().getApiUrl().replaceAll("/+$", "");
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(base + path))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form(payload)))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            Map<String, Object> body = objectMapper.readValue(response.body(), new TypeReference<>() {
            });
            Object errorCode = body.get("errorCode");
            if (errorCode != null && !"0".equals(String.valueOf(errorCode))) {
                Object message = body.get("errorMessage");
                throw new BusinessException("Альфа-Банк отклонил запрос: "
                        + (message == null ? errorCode : message));
            }
            return body;
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("Не удалось связаться с эквайрингом Альфа-Банка.");
        }
    }

    private static String form(Map<String, String> payload) {
        StringJoiner joiner = new StringJoiner("&");
        payload.forEach((key, value) -> joiner.add(
                URLEncoder.encode(key, StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8)
        ));
        return joiner.toString();
    }

    private static String sanitizeDescription(String description) {
        if (description == null) {
            return "";
        }
        String cleaned = description.replace("%", " ").replace("+", " ").replace("\r", " ").replace("\n", " ").trim();
        return cleaned.length() > 99 ? cleaned.substring(0, 99) : cleaned;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }
}
