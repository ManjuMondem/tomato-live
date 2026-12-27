package com.tomato.live.dto;

import java.util.UUID;

public record OrderTrackingResponse(
        UUID orderId,
        String status,
        UUID riderId,
        Double riderLatitude,
        Double riderLongitude,
        Double deliveryLatitude,
        Double deliveryLongitude,
        Double distanceKm,
        Integer etaMinutes
) {
}