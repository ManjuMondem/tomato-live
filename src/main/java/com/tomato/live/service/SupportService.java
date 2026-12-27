package com.tomato.live.service;

import com.tomato.live.dto.SupportRequest;
import com.tomato.live.dto.SupportResponse;
import com.tomato.live.dto.OrderTrackingResponse;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.User;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class SupportService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderTrackingService trackingService;

    public SupportService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            OrderTrackingService trackingService) {

        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.trackingService = trackingService;
    }

    public SupportResponse ask(
            String email, SupportRequest request) {

        User customer = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        if (request.orderId() == null) {
            return new SupportResponse(
                    null,
                    "Please provide your order ID so I can help you.",
                    null,
                    null
            );
        }

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (!order.getCustomerId().equals(customer.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        String status = order.getStatus().toString();
        String payment = order.getPaymentStatus().toString();

        String question = request.question()
                .toLowerCase(Locale.ROOT);

        String answer;

        if (question.contains("refund")) {

            answer = "Your payment status is " + payment
                    + ". Please contact support to request a refund.";

        } else if (question.contains("payment")
                || question.contains("paid")) {

            answer = "Your current payment status is " + payment;

        } else if (question.contains("cancel")) {

            answer = "Your order status is " + status
                    + ". Cancellation depends on the current order stage.";

        } else if (question.contains("where")
                || question.contains("eta")
                || question.contains("when")
                || question.contains("late")
                || question.contains("delivery")
                || question.contains("track")) {

            OrderTrackingResponse tracking =
                    trackingService.trackOrder(
                            email, order.getId());

            if ("DELIVERED".equals(status)) {

                answer = "Your order has been delivered.";

            } else if ("CANCELLED".equals(status)) {

                answer = "Your order has been cancelled.";

            } else if (tracking.etaMinutes() != null) {

                answer = "Your order status is " + status
                        + ". Estimated delivery time is "
                        + tracking.etaMinutes() + " minutes.";

            } else {

                answer = "Your order status is " + status
                        + ". Delivery ETA is currently unavailable.";
            }

        } else {

            answer = "Your order status is " + status
                    + " and your payment status is " + payment
                    + ". I can help with tracking, payment and cancellation.";
        }

        return new SupportResponse(
                order.getId(),
                answer,
                status,
                payment
        );
    }
}