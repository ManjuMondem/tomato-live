package com.tomato.live.controller;

import com.tomato.live.dto.OrderRequest;
import com.tomato.live.dto.OrderResponse;
import com.tomato.live.service.OrderService;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public OrderResponse createOrder(
            Authentication authentication,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody OrderRequest request) {

        return orderService.createOrder(
                authentication.getName(),
                idempotencyKey,
                request
        );
    }

    @GetMapping
    public List<OrderResponse> getCustomerOrders(
            Authentication authentication) {

        return orderService.getCustomerOrders(
                authentication.getName()
        );
    }
}