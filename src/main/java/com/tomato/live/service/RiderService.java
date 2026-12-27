package com.tomato.live.service;

import com.tomato.live.dto.RiderLocationRequest;
import com.tomato.live.dto.RiderStatusRequest;
import com.tomato.live.dto.RiderResponse;
import com.tomato.live.entity.Rider;
import com.tomato.live.entity.User;
import com.tomato.live.entity.Role;
import com.tomato.live.repository.RiderRepository;
import com.tomato.live.repository.UserRepository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.UUID;

@Service
public class RiderService {

    private final RiderRepository riderRepository;
    private final UserRepository userRepository;
    private final StringRedisTemplate redis;

    public RiderService(
            RiderRepository riderRepository,
            UserRepository userRepository,
            StringRedisTemplate redis) {

        this.riderRepository = riderRepository;
        this.userRepository = userRepository;
        this.redis = redis;
    }

    @Transactional
    public RiderResponse getProfile(String email) {

        Rider rider = getOrCreateRider(email);

        return toResponse(rider);
    }

    @Transactional
    public RiderResponse updateLocation(
            String email,
            RiderLocationRequest request) {

        Rider rider = getOrCreateRider(email);

        String location = request.latitude()
                + "," + request.longitude();

        redis.opsForValue().set(
                locationKey(rider.getId()),
                location,
                Duration.ofMinutes(5)
        );

        return toResponse(rider);
    }

    @Transactional
    public RiderResponse updateStatus(
            String email,
            RiderStatusRequest request) {

        Rider rider = getOrCreateRider(email);

        if (Boolean.TRUE.equals(request.online())) {

            redis.opsForValue().set(
                    statusKey(rider.getId()),
                    "true"
            );

        } else {

            redis.delete(statusKey(rider.getId()));
            redis.delete(locationKey(rider.getId()));
        }

        return toResponse(rider);
    }

    private Rider getOrCreateRider(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        ));

        if (user.getRole() != Role.RIDER) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only riders can access this resource"
            );
        }

        return riderRepository.findById(user.getId())
                .orElseGet(() -> {

                    Rider rider = new Rider();

                    rider.setId(user.getId());
                    rider.setCapacity(2);
                    rider.setActiveOrders(0);

                    return riderRepository.save(rider);
                });
    }

    public boolean isOnline(UUID riderId) {

        return "true".equals(
                redis.opsForValue().get(
                        statusKey(riderId)
                )
        );
    }

    public double[] getLocation(UUID riderId) {

        String location = redis.opsForValue()
                .get(locationKey(riderId));

        if (location == null) {
            return null;
        }

        String[] coordinates = location.split(",");

        return new double[]{
                Double.parseDouble(coordinates[0]),
                Double.parseDouble(coordinates[1])
        };
    }

    private RiderResponse toResponse(Rider rider) {

        double[] location = getLocation(rider.getId());

        return new RiderResponse(
                rider.getId(),
                rider.getCapacity(),
                rider.getActiveOrders(),
                isOnline(rider.getId()),
                location == null ? null : location[0],
                location == null ? null : location[1]
        );
    }

    private String statusKey(UUID riderId) {

        return "rider:" + riderId + ":online";
    }

    private String locationKey(UUID riderId) {

        return "rider:" + riderId + ":location";
    }
    public double[] getRiderLocation(UUID riderId) {

        String location = redis.opsForValue()
                .get(locationKey(riderId));

        if (location == null) {
            return null;
        }

        String[] coordinates = location.split(",");

        return new double[]{
                Double.parseDouble(coordinates[0]),
                Double.parseDouble(coordinates[1])
        };
    }
}