package com.tomato.live.dto;

import java.time.Instant;
import java.util.UUID;

public record DispatchOfferResponse(
        UUID id,
        UUID orderId,
        UUID riderId,
        String status,
        Instant createdAt,
        Instant expiresAt
) {
}