package com.tomato.live.dto;

import java.util.UUID;

public record RiderResponse(

        UUID id,
        int capacity,
        int activeOrders,
        boolean online,
        Double latitude,
        Double longitude

) {
}