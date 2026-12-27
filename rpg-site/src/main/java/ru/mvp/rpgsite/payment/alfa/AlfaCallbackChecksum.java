package ru.mvp.rpgsite.payment.alfa;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class AlfaCallbackChecksum {

    private AlfaCallbackChecksum() {
    }

    public static String payload(Map<String, String> params) {
        TreeMap<String, String> sorted = new TreeMap<>();
        params.forEach((key, value) -> {
            if (key == null || "checksum".equalsIgnoreCase(key) || "sign_alias".equalsIgnoreCase(key)) {
                return;
            }
            sorted.put(key, value == null ? "" : value);
        });
        StringBuilder builder = new StringBuilder();
        sorted.forEach((key, value) -> builder.append(key).append(';').append(value).append(';'));
        return builder.toString();
    }

    public static String sign(Map<String, String> params, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(payload(params).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().withUpperCase().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("Не удалось посчитать контрольную сумму callback Альфа-Банка.", ex);
        }
    }

    public static boolean matches(Map<String, String> params, String secret, String checksum) {
        if (secret == null || secret.isBlank() || checksum == null || checksum.isBlank()) {
            return false;
        }
        String expected = sign(params, secret);
        return expected.equals(checksum.trim().toUpperCase(Locale.ROOT));
    }
}
