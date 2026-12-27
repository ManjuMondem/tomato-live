package com.tomato.live.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record EvalActorsRequest(

        @Min(0) @Max(1000)
        int riders,

        @Min(0) @Max(1000)
        int restaurants,

        @Min(0) @Max(1000)
        int customers,

        @NotNull @Valid
        Near near,

        @JsonProperty("rider_capacity")
        @Min(1)
        int riderCapacity

) {
    public record Near(

            @NotNull
            @DecimalMin("-85.05112878")
            @DecimalMax("85.05112878")
            Double lat,

            @NotNull
            @DecimalMin("-180")
            @DecimalMax("180")
            Double lng

    ) {
    }
}