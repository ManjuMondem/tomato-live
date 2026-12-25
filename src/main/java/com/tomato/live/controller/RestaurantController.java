package com.tomato.live.controller;

import com.tomato.live.dto.RestaurantRequest;
import com.tomato.live.dto.RestaurantResponse;
import com.tomato.live.service.RestaurantService;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(
            RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PutMapping("/restaurant/profile")
    public RestaurantResponse createOrUpdate(
            Authentication authentication,
            @Valid @RequestBody RestaurantRequest request) {

        return restaurantService.createOrUpdate(
                authentication.getName(),
                request
        );
    }

    @GetMapping("/restaurants")
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/restaurants/{id}")
    public RestaurantResponse getRestaurant(
            @PathVariable UUID id) {

        return restaurantService.getRestaurant(id);
    }
}