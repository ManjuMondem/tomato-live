package com.tomato.live.dto;

import java.util.UUID;

public record SupportResponse(

        UUID orderId,
        String answer,
        String orderStatus,
        String paymentStatus

) {
}