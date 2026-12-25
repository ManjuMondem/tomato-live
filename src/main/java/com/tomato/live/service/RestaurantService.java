package com.tomato.live.service;

import com.tomato.live.dto.RestaurantRequest;
import com.tomato.live.dto.RestaurantResponse;
import com.tomato.live.entity.Restaurant;
import com.tomato.live.entity.User;
import com.tomato.live.repository.RestaurantRepository;
import com.tomato.live.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public RestaurantService(
            RestaurantRepository restaurantRepository,
            UserRepository userRepository) {

        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public RestaurantResponse createOrUpdate(
            String email,
            RestaurantRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        Restaurant restaurant = restaurantRepository
                .findById(user.getId())
                .orElseGet(Restaurant::new);

        restaurant.setId(user.getId());
        restaurant.setName(request.name().trim());
        restaurant.setLatitude(request.latitude());
        restaurant.setLongitude(request.longitude());

        Restaurant saved =
                restaurantRepository.save(restaurant);

        return toResponse(saved);
    }

    public List<RestaurantResponse> getAllRestaurants() {

        return restaurantRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public RestaurantResponse getRestaurant(UUID id) {

        Restaurant restaurant = restaurantRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Restaurant not found"
                        )
                );

        return toResponse(restaurant);
    }

    private RestaurantResponse toResponse(
            Restaurant restaurant) {

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getLatitude(),
                restaurant.getLongitude()
        );
    }
}