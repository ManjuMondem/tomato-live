package com.tomato.live.repository;

import com.tomato.live.entity.DispatchJob;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DispatchJobRepository
        extends JpaRepository<DispatchJob, UUID> {

    Optional<DispatchJob> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);

    @Query(value = """
            SELECT * FROM dispatch_jobs
            WHERE status = 'PENDING'
            AND available_at <= :now
            ORDER BY available_at
            LIMIT 10
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<DispatchJob> findPendingJobs(
            @Param("now") Instant now
    );
}