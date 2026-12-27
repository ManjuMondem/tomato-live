package com.tomato.live.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record OrderRequest(

        @NotNull
        UUID restaurantId,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal total,

        @NotNull
        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        Double deliveryLatitude,

        @NotNull
        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        Double deliveryLongitude

) {
}