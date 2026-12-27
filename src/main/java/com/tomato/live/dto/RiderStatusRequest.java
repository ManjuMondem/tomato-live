package com.tomato.live.dto;

import jakarta.validation.constraints.NotNull;

public record RiderStatusRequest(

        @NotNull
        Boolean online

) {
}