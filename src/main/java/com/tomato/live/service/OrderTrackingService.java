package com.tomato.live.service;

import com.tomato.live.dto.OrderTrackingResponse;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.User;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class OrderTrackingService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RiderService riderService;
    private final EtaService etaService;

    public OrderTrackingService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            RiderService riderService,
            EtaService etaService) {

        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.riderService = riderService;
        this.etaService = etaService;
    }

    public OrderTrackingResponse trackOrder(
            String email, UUID orderId) {

        User customer = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (!order.getCustomerId().equals(customer.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        Double riderLat = null;
        Double riderLng = null;
        Double distance = null;
        Integer eta = null;

        if (order.getRiderId() != null) {

            double[] location = riderService.getRiderLocation(
                    order.getRiderId());

            if (location != null) {

                riderLat = location[0];
                riderLng = location[1];

                distance = etaService.calculateDistance(
                        riderLat,
                        riderLng,
                        order.getDeliveryLatitude(),
                        order.getDeliveryLongitude());

                eta = etaService.calculateEta(distance);

                distance = Math.round(distance * 100.0) / 100.0;
            }
        }

        if ("DELIVERED".equals(order.getStatus().toString())) {
            eta = 0;
        }

        return new OrderTrackingResponse(
                order.getId(),
                order.getStatus().toString(),
                order.getRiderId(),
                riderLat,
                riderLng,
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude(),
                distance,
                eta
        );
    }
}