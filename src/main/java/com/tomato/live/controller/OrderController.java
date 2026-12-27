package com.tomato.live.controller;

import com.tomato.live.dto.OrderRequest;
import com.tomato.live.dto.OrderResponse;
import com.tomato.live.service.OrderService;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import java.util.List;

import com.tomato.live.dto.OrderStatusRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping({"/api/customer/orders", "/api/orders"})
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
    @GetMapping("/{id}")
    public OrderResponse getOrderById(
            Authentication authentication,
            @PathVariable UUID id) {

        return orderService.getOrderById(
                authentication.getName(),
                id
        );
    }
    @PostMapping("/{id}/status")
    public OrderResponse updateStatus(
            Authentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody OrderStatusRequest request) {

        String email = authentication.getName();

        boolean isRestaurant = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_RESTAURANT"));

        boolean isRider = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_RIDER"));

        if (isRestaurant) {
            return orderService.updateRestaurantOrderStatus(
                    email, id, request);
        }

        if (isRider) {
            return switch (request.status()) {
                case "PICKED_UP" ->
                        orderService.pickupOrder(email, id);

                case "DELIVERED" ->
                        orderService.deliverOrder(email, id);

                default -> throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid rider status transition");
            };
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Access denied");
    }
}