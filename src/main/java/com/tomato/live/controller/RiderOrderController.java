package com.tomato.live.controller;

import com.tomato.live.dto.OrderResponse;
import com.tomato.live.service.OrderService;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rider/orders")
public class RiderOrderController {

    private final OrderService orderService;

    public RiderOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderResponse> getOrders(
            Principal principal) {

        return orderService.getRiderOrders(
                principal.getName()
        );
    }

    @PostMapping("/{orderId}/pickup")
    public OrderResponse pickupOrder(
            Principal principal,
            @PathVariable UUID orderId) {

        return orderService.pickupOrder(
                principal.getName(),
                orderId
        );
    }

    @PostMapping("/{orderId}/deliver")
    public OrderResponse deliverOrder(
            Principal principal,
            @PathVariable UUID orderId) {

        return orderService.deliverOrder(
                principal.getName(),
                orderId
        );
    }
}