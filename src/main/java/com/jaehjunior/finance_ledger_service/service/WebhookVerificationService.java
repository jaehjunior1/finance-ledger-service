
package com.jaehjunior.finance_ledger_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class WebhookVerificationService {

    @Value("${payment.webhook.secret}")
    private String webhookSecret;

    public boolean verifySignature(String payload, String signature) {

        if (payload == null || signature == null || webhookSecret == null
                || webhookSecret.isBlank()) {
            return false;
        }

        try {
            String suppliedSignature = signature.trim();

            if (suppliedSignature.startsWith("sha256=")) {
                suppliedSignature = suppliedSignature.substring(7);
            }

            byte[] suppliedBytes =
                    HexFormat.of().parseHex(suppliedSignature);

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] expectedBytes = mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8)
            );

            return MessageDigest.isEqual(expectedBytes, suppliedBytes);

        } catch (Exception ex) {
            return false;
        }
    }
}
