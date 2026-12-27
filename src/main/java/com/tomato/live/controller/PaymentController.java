package com.tomato.live.controller;

import com.tomato.live.dto.PaymentWebhookRequest;
import com.tomato.live.service.PaymentService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @Value("${payment.webhook.secret}")
    private String webhookSecret;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/webhook")
    public Map<String, String> webhook(
            @RequestHeader(
                    value = "X-Webhook-Secret",
                    required = false
            ) String secret,
            @Valid @RequestBody PaymentWebhookRequest request) {

        if (secret == null || webhookSecret.isBlank() ||
                !MessageDigest.isEqual(
                        webhookSecret.getBytes(StandardCharsets.UTF_8),
                        secret.getBytes(StandardCharsets.UTF_8))) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid webhook secret"
            );
        }

        return paymentService.processPayment(request);
    }
}