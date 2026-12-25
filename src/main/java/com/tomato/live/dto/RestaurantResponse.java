package com.tomato.live.dto;

import java.util.UUID;

public record RestaurantResponse(

        UUID id,
        String name,
        double latitude,
        double longitude

) {
}