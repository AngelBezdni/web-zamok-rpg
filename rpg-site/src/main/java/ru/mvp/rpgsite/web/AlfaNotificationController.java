package ru.mvp.rpgsite.web;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.payment.PaymentService;

@RestController
public class AlfaNotificationController {

    private final PaymentService payments;

    public AlfaNotificationController(PaymentService payments) {
        this.payments = payments;
    }

    @RequestMapping(
            value = "/api/payments/alfa/notify",
            method = {RequestMethod.GET, RequestMethod.POST},
            produces = MediaType.TEXT_PLAIN_VALUE
    )
    public ResponseEntity<String> notify(HttpServletRequest request) {
        try {
            payments.handleAlfaNotification(readParams(request));
            return ResponseEntity.ok("OK");
        } catch (BusinessException ex) {
            return ResponseEntity.badRequest().body("ERROR");
        }
    }

    private static Map<String, String> readParams(HttpServletRequest request) {
        Map<String, String> params = new LinkedHashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values != null && values.length > 0) {
                params.put(key, values[0]);
            }
        });
        return params;
    }
}
