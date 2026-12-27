package com.tomato.live.repository;

import com.tomato.live.entity.DispatchOffer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DispatchOfferRepository
        extends JpaRepository<DispatchOffer, UUID> {

    List<DispatchOffer> findByRiderIdAndStatus(
            UUID riderId,
            String status
    );

    List<DispatchOffer> findByOrderId(UUID orderId);

    List<DispatchOffer> findByStatusAndExpiresAtBefore(
            String status,
            Instant expiresAt
    );

    boolean existsByOrderIdAndStatus(
            UUID orderId,
            String status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DispatchOffer d WHERE d.id = :id")
    Optional<DispatchOffer> findByIdForUpdate(
            @Param("id") UUID id
    );
}