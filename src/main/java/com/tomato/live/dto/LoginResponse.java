package com.tomato.live.dto;

public record LoginResponse(
        String token,
        String tokenType
) {
}