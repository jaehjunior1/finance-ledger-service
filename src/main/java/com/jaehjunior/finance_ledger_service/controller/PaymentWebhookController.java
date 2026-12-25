
package com.jaehjunior.finance_ledger_service.controller;

import com.jaehjunior.finance_ledger_service.service.WebhookVerificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

    private final WebhookVerificationService verificationService;

    public PaymentWebhookController(
            WebhookVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @PostMapping("/payment-gateway")
    public ResponseEntity<Map<String, String>> receivePaymentWebhook(
            @RequestHeader("X-Signature") String signature,
            @RequestBody String payload) {

        boolean verified = verificationService.verifySignature(
                payload,
                signature
        );

        if (!verified) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid webhook signature."
            );
        }

        return ResponseEntity.ok(Map.of(
                "status", "verified",
                "message", "Webhook signature verified successfully."
        ));
    }
}
