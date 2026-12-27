package com.tomato.live.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record SupportRequest(

        UUID orderId,

        @NotBlank
        @Size(max = 1000)
        String question

) {
}