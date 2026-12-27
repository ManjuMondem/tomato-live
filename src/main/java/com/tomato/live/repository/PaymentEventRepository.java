package com.tomato.live.repository;

import com.tomato.live.entity.PaymentEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentEventRepository
        extends JpaRepository<PaymentEvent, String> {

    @Modifying
    @Query(value = """
            INSERT INTO payment_events
            (id, order_id, event_type, amount, processed_at)
            VALUES
            (:id, :orderId, :eventType, :amount, NOW())
            ON CONFLICT (id) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("id") String id,
            @Param("orderId") UUID orderId,
            @Param("eventType") String eventType,
            @Param("amount") BigDecimal amount
    );
}