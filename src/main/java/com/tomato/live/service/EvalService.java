package com.tomato.live.service;

import com.tomato.live.dto.*;
import com.tomato.live.entity.*;
import com.tomato.live.repository.*;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class EvalService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final RiderRepository riderRepository;
    private final JwtService jwtService;
    private final RiderService riderService;
    private final PasswordEncoder passwordEncoder;

    public EvalService(
            UserRepository userRepository,
            RestaurantRepository restaurantRepository,
            RiderRepository riderRepository,
            JwtService jwtService,
            RiderService riderService,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.riderRepository = riderRepository;
        this.jwtService = jwtService;
        this.riderService = riderService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Map<String, Object> createActors(
            EvalActorsRequest request) {

        List<Map<String, Object>> riders = new ArrayList<>();
        List<Map<String, Object>> restaurants = new ArrayList<>();
        List<Map<String, Object>> customers = new ArrayList<>();

        String passwordHash = passwordEncoder.encode(
                UUID.randomUUID().toString()
        );

        double lat = request.near().lat();
        double lng = request.near().lng();

        // Create riders
        for (int i = 0; i < request.riders(); i++) {

            User user = createUser(
                    Role.RIDER, i, passwordHash
            );

            Rider rider = new Rider();

            rider.setId(user.getId());
            rider.setCapacity(request.riderCapacity());
            rider.setActiveOrders(0);

            riderRepository.save(rider);

            riderService.updateStatus(
                    user.getEmail(),
                    new RiderStatusRequest(true)
            );

            riderService.updateLocation(
                    user.getEmail(),
                    new RiderLocationRequest(
                            nearbyLatitude(lat),
                            nearbyLongitude(lng)
                    )
            );

            riders.add(toActor(user));
        }

        // Create restaurants
        for (int i = 0; i < request.restaurants(); i++) {

            User user = createUser(
                    Role.RESTAURANT, i, passwordHash
            );

            Restaurant restaurant = new Restaurant();

            restaurant.setId(user.getId());
            restaurant.setName(user.getName());
            restaurant.setLatitude(nearbyLatitude(lat));
            restaurant.setLongitude(nearbyLongitude(lng));

            restaurantRepository.save(restaurant);

            restaurants.add(toActor(user));
        }

        // Create customers
        for (int i = 0; i < request.customers(); i++) {

            User user = createUser(
                    Role.CUSTOMER, i, passwordHash
            );

            customers.add(toActor(user));
        }

        return Map.of(
                "riders", riders,
                "restaurants", restaurants,
                "customers", customers
        );
    }

    private User createUser(
            Role role,
            int index,
            String passwordHash) {

        User user = new User();

        String prefix = role.name()
                .toLowerCase(Locale.ROOT);

        user.setName(prefix + "-" + index);

        user.setEmail(
                prefix + "-" + UUID.randomUUID()
                        + "@eval.example"
        );

        user.setPasswordHash(passwordHash);
        user.setRole(role);

        return userRepository.saveAndFlush(user);
    }

    private Map<String, Object> toActor(User user) {

        return Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "token", jwtService.generateToken(user)
        );
    }

    private double nearbyLatitude(double latitude) {

        double value = latitude
                + ThreadLocalRandom.current()
                .nextDouble(-0.005, 0.005);

        return Math.max(-85.05112878,
                Math.min(85.05112878, value));
    }

    private double nearbyLongitude(double longitude) {

        double value = longitude
                + ThreadLocalRandom.current()
                .nextDouble(-0.005, 0.005);

        return ((value + 540) % 360) - 180;
    }
}