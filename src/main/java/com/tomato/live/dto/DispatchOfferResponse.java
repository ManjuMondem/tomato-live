package com.tomato.live.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

public record DispatchOfferResponse(

        @JsonProperty("offer_id")
        UUID id,

        @JsonProperty("order_id")
        UUID orderId,

        @JsonProperty("rider_id")
        UUID riderId,

        String status,

        @JsonProperty("created_at")
        Instant createdAt,

        @JsonProperty("expires_at")
        Instant expiresAt

) {
}