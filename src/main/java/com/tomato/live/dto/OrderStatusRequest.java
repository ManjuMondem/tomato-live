package com.tomato.live.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OrderStatusRequest(

        @NotBlank
        @Pattern(regexp = "ACCEPTED|READY|CANCELLED|PICKED_UP|DELIVERED")
        String status

) {
}