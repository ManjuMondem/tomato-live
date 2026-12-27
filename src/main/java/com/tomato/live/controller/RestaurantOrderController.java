package com.tomato.live.controller;

import com.tomato.live.dto.OrderResponse;
import com.tomato.live.dto.OrderStatusRequest;
import com.tomato.live.service.OrderService;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/restaurant/orders")
public class RestaurantOrderController {

    private final OrderService orderService;

    public RestaurantOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderResponse> getOrders(
            Authentication authentication) {

        return orderService.getRestaurantOrders(
                authentication.getName()
        );
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(
            Authentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody OrderStatusRequest request) {

        return orderService.updateRestaurantOrderStatus(
                authentication.getName(),
                id,
                request
        );
    }
}