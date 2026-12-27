package com.tomato.live.controller;

import com.tomato.live.dto.OrderTrackingResponse;
import com.tomato.live.service.OrderTrackingService;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderTrackingController {

    private final OrderTrackingService trackingService;

    public OrderTrackingController(
            OrderTrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/{orderId}/track")
    public OrderTrackingResponse trackOrder(
            @PathVariable UUID orderId,
            Principal principal) {

        return trackingService.trackOrder(
                principal.getName(),
                orderId
        );
    }
}