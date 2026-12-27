package com.tomato.live.service;

import com.tomato.live.dto.PaymentWebhookRequest;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.PaymentEvent;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.PaymentEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class PaymentService {

    private final PaymentEventRepository paymentEventRepository;
    private final OrderRepository orderRepository;

    public PaymentService(
            PaymentEventRepository paymentEventRepository,
            OrderRepository orderRepository) {

        this.paymentEventRepository = paymentEventRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Map<String, String> processPayment(
            PaymentWebhookRequest request) {

        Order order = orderRepository
                .findByIdForUpdate(request.orderId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        ));

        if (order.getTotal().compareTo(request.amount()) != 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount mismatch"
            );
        }

        int inserted = paymentEventRepository.insertIfAbsent(
                request.eventId(),
                request.orderId(),
                request.eventType(),
                request.amount()
        );

        if (inserted == 0) {

            PaymentEvent existing = paymentEventRepository
                    .findById(request.eventId())
                    .orElseThrow();

            if (!existing.getOrderId().equals(request.orderId())
                    || !existing.getEventType().equals(request.eventType())
                    || existing.getAmount().compareTo(request.amount()) != 0) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Event ID reused with different data"
                );
            }

            return Map.of(
                    "message", "Event already processed"
            );
        }

        if (!"PAID".equals(order.getPaymentStatus())) {

            if ("PAYMENT_SUCCESS".equals(request.eventType())) {

                order.setPaymentStatus("PAID");

            } else {

                order.setPaymentStatus("FAILED");
            }

            orderRepository.save(order);
        }

        return Map.of(
                "message", "Payment event processed",
                "paymentStatus", order.getPaymentStatus()
        );
    }
}