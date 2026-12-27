package com.tomato.live.service;

import com.tomato.live.dto.OrderRequest;
import com.tomato.live.dto.OrderResponse;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.User;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.UserRepository;
import com.tomato.live.repository.RestaurantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

import java.util.UUID;
import com.tomato.live.dto.OrderStatusRequest;

import com.tomato.live.entity.Rider;
import com.tomato.live.repository.RiderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final DispatchService dispatchService;
    private final RiderRepository riderRepository;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            RestaurantRepository restaurantRepository,
            DispatchService dispatchService,
            RiderRepository riderRepository) {

        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.dispatchService = dispatchService;
        this.riderRepository = riderRepository;
    }

    @Transactional
    public OrderResponse createOrder(
            String email,
            String idempotencyKey,
            OrderRequest request) {

        if (idempotencyKey == null ||
                idempotencyKey.isBlank() ||
                idempotencyKey.length() > 255) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid Idempotency-Key"
            );
        }

        User customer = userRepository
                .findByEmailForUpdate(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Customer not found"
                        ));

        String requestHash = generateHash(request);

        Optional<Order> existingOrder =
                orderRepository
                        .findByCustomerIdAndIdempotencyKey(
                                customer.getId(),
                                idempotencyKey
                        );

        if (existingOrder.isPresent()) {

            Order existing = existingOrder.get();

            if (!existing.getRequestHash().equals(requestHash)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key already used with different data"
                );
            }

            return toResponse(existing);
        }

        if (!restaurantRepository.existsById(
                request.restaurantId())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Restaurant not found"
            );
        }

        Order order = new Order();

        order.setCustomerId(customer.getId());
        order.setRestaurantId(request.restaurantId());
        order.setTotal(request.total());
        order.setDeliveryLatitude(request.deliveryLatitude());
        order.setDeliveryLongitude(request.deliveryLongitude());
        order.setStatus("PLACED");
        order.setPaymentStatus("PENDING");
        order.setIdempotencyKey(idempotencyKey);
        order.setRequestHash(requestHash);

        Order saved = orderRepository.save(order);

        return toResponse(saved);
    }

    public List<OrderResponse> getCustomerOrders(String email) {

        User customer = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Customer not found"
                        ));

        return orderRepository
                .findByCustomerId(customer.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private String generateHash(OrderRequest request) {

        String data = request.restaurantId() + "|" +
                request.total().stripTrailingZeros().toPlainString() + "|" +
                request.deliveryLatitude() + "|" +
                request.deliveryLongitude();

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    data.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 unavailable", e
            );
        }
    }

    private OrderResponse toResponse(Order order) {

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getRestaurantId(),
                order.getRiderId(),
                order.getStatus(),
                order.getTotal(),
                order.getPaymentStatus(),
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
    public List<OrderResponse> getRestaurantOrders(String email) {

        User restaurant = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Restaurant not found"
                        ));

        return orderRepository
                .findByRestaurantId(restaurant.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateRestaurantOrderStatus(
            String email,
            UUID orderId,
            OrderStatusRequest request) {

        User restaurant = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Restaurant not found"
                        ));

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        ));

        if (!order.getRestaurantId().equals(restaurant.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Order does not belong to this restaurant"
            );
        }

        String current = order.getStatus();
        String next = request.status();

        if (current.equals(next)) {
            return toResponse(order);
        }

        boolean validTransition = switch (current) {

            case "PLACED" ->
                    next.equals("ACCEPTED") ||
                            next.equals("CANCELLED");

            case "ACCEPTED" ->
                    next.equals("READY") ||
                            next.equals("CANCELLED");

            default -> false;
        };

        if (!validTransition) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid order status transition"
            );
        }

        if (next.equals("ACCEPTED") &&
                !"PAID".equals(order.getPaymentStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order payment is not completed"
            );
        }

        if (next.equals("CANCELLED") &&
                "PAID".equals(order.getPaymentStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Paid order requires refund processing"
            );
        }

        order.setStatus(next);

        orderRepository.save(order);

        if ("READY".equals(next)) {
            dispatchService.createDispatchJob(order.getId());
        }

        return toResponse(order);
    }
    @Transactional(readOnly = true)
    public List<OrderResponse> getRiderOrders(String email) {

        UUID riderId = getDeliveryRiderId(email);

        return orderRepository.findByRiderId(riderId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse pickupOrder(
            String email, UUID orderId) {

        UUID riderId = getDeliveryRiderId(email);

        Order order = getAssignedOrder(riderId, orderId);

        if ("PICKED_UP".equals(order.getStatus())) {
            return toResponse(order);
        }

        if (!"READY".equals(order.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order is not ready for pickup"
            );
        }

        order.setStatus("PICKED_UP");

        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse deliverOrder(
            String email, UUID orderId) {

        UUID riderId = getDeliveryRiderId(email);

        Order order = getAssignedOrder(riderId, orderId);

        if ("DELIVERED".equals(order.getStatus())) {
            return toResponse(order);
        }

        if (!"PICKED_UP".equals(order.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order must be picked up first"
            );
        }

        Rider rider = riderRepository
                .findByIdForUpdate(riderId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rider not found"
                        ));

        if (rider.getActiveOrders() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid rider active order count"
            );
        }

        order.setStatus("DELIVERED");

        rider.setActiveOrders(
                rider.getActiveOrders() - 1
        );

        riderRepository.save(rider);

        return toResponse(orderRepository.save(order));
    }

    private UUID getDeliveryRiderId(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rider not found"
                        ))
                .getId();
    }

    private Order getAssignedOrder(
            UUID riderId, UUID orderId) {

        Order order = orderRepository
                .findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        ));

        if (!riderId.equals(order.getRiderId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Order is not assigned to this rider"
            );
        }

        return order;
    }
    public OrderResponse getOrderById(
            String email, UUID orderId) {

        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        boolean allowed = switch (user.getRole().name()) {
            case "CUSTOMER" ->
                    user.getId().equals(order.getCustomerId());

            case "RESTAURANT" ->
                    user.getId().equals(order.getRestaurantId());

            case "RIDER" ->
                    user.getId().equals(order.getRiderId());

            case "ADMIN" -> true;

            default -> false;
        };

        if (!allowed) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        return toResponse(order);
    }
}