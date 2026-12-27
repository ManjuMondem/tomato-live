package com.tomato.live.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(

        UUID id,
        UUID customerId,
        UUID restaurantId,
        UUID riderId,
        String status,
        BigDecimal total,
        String paymentStatus,
        double deliveryLatitude,
        double deliveryLongitude,
        Instant createdAt,
        Instant updatedAt

) {
}