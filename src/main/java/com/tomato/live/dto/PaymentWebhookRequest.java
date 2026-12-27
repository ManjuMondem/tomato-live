package com.tomato.live.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record PaymentWebhookRequest(

        @NotBlank
        @Size(max = 255)
        String eventId,

        @NotNull
        UUID orderId,

        @NotBlank
        @Pattern(regexp = "PAYMENT_SUCCESS|PAYMENT_FAILED")
        String eventType,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal amount

) {
}