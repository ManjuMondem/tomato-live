package com.tomato.live.service;

import com.tomato.live.entity.*;
import com.tomato.live.repository.*;
import com.tomato.live.util.DistanceCalculator;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

import com.tomato.live.dto.DispatchOfferResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DispatchService {

    private static final int MAX_ATTEMPTS = 10;
    private static final int RETRY_DELAY_SECONDS = 10;

    private final DispatchJobRepository jobRepository;
    private final DispatchOfferRepository offerRepository;
    private final RiderRepository riderRepository;
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final RiderService riderService;

    public DispatchService(
            DispatchJobRepository jobRepository,
            DispatchOfferRepository offerRepository,
            RiderRepository riderRepository,
            OrderRepository orderRepository,
            RestaurantRepository restaurantRepository,
            RiderService riderService) {

        this.jobRepository = jobRepository;
        this.offerRepository = offerRepository;
        this.riderRepository = riderRepository;
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
        this.riderService = riderService;
    }

    @Transactional
    public void createDispatchJob(UUID orderId) {

        orderRepository.findByIdForUpdate(orderId)
                .orElseThrow();

        if (jobRepository.existsByOrderId(orderId)) {
            return;
        }

        DispatchJob job = new DispatchJob();

        job.setOrderId(orderId);
        job.setStatus("PENDING");
        job.setAttempts(0);
        job.setAvailableAt(Instant.now());

        jobRepository.save(job);
    }

    @Transactional
    public void processPendingJobs() {

        List<DispatchJob> jobs =
                jobRepository.findPendingJobs(Instant.now());

        for (DispatchJob job : jobs) {
            processJob(job);
        }
    }

    private void processJob(DispatchJob job) {

        UUID orderId = job.getOrderId();

        Order order = orderRepository.findById(orderId)
                .orElse(null);

        if (order == null) {
            job.setStatus("FAILED");
            jobRepository.save(job);
            return;
        }

        if (order.getRiderId() != null) {
            job.setStatus("COMPLETED");
            jobRepository.save(job);
            return;
        }

        if (!"READY".equals(String.valueOf(order.getStatus()))) {
            job.setStatus("FAILED");
            jobRepository.save(job);
            return;
        }

        if (offerRepository.existsByOrderIdAndStatus(
                orderId, "PENDING")) {

            job.setAvailableAt(
                    Instant.now().plusSeconds(5)
            );

            jobRepository.save(job);
            return;
        }

        Restaurant restaurant = restaurantRepository
                .findById(order.getRestaurantId())
                .orElse(null);

        if (restaurant == null) {
            job.setStatus("FAILED");
            jobRepository.save(job);
            return;
        }
        if (job.getAttempts() >= MAX_ATTEMPTS) {

            job.setStatus("FAILED");
            jobRepository.save(job);
            return;
        }
        Set<UUID> attemptedRiders = new HashSet<>();

        for (DispatchOffer offer :
                offerRepository.findByOrderId(orderId)) {

            if (!"EXPIRED".equals(offer.getStatus())) {
                attemptedRiders.add(offer.getRiderId());
            }
        }
        Rider nearestRider = null;

        double minimumDistance = Double.MAX_VALUE;

        List<Rider> riders =
                riderRepository.findAvailableRiders();

        for (Rider rider : riders) {

            if (attemptedRiders.contains(rider.getId())) {
                continue;
            }

            if (!riderService.isOnline(rider.getId())) {
                continue;
            }

            double[] location =
                    riderService.getLocation(rider.getId());

            if (location == null) {
                continue;
            }

            double distance = DistanceCalculator.calculate(
                    restaurant.getLatitude(),
                    restaurant.getLongitude(),
                    location[0],
                    location[1]
            );

            if (distance < minimumDistance) {

                minimumDistance = distance;
                nearestRider = rider;
            }
        }

        if (nearestRider == null) {

            job.setAttempts(job.getAttempts() + 1);

            if (job.getAttempts() >= MAX_ATTEMPTS) {
                job.setStatus("FAILED");
            } else {
                job.setAvailableAt(
                        Instant.now().plusSeconds(RETRY_DELAY_SECONDS)
                );
            }

            jobRepository.save(job);
            return;
        }

        DispatchOffer offer = new DispatchOffer();

        offer.setOrderId(orderId);
        offer.setRiderId(nearestRider.getId());
        offer.setStatus("PENDING");
        offer.setCreatedAt(Instant.now());
        offer.setExpiresAt(
                Instant.now().plusSeconds(300
        ));

        offerRepository.save(offer);

        job.setStatus("PENDING");
        job.setAttempts(job.getAttempts() + 1);
        job.setAvailableAt(offer.getExpiresAt());

        jobRepository.save(job);
    }
    @Transactional
    public void expirePendingOffers() {

        List<DispatchOffer> expiredOffers =
                offerRepository.findByStatusAndExpiresAtBefore(
                        "PENDING",
                        Instant.now()
                );

        for (DispatchOffer expiredOffer : expiredOffers) {

            DispatchOffer offer = offerRepository
                    .findByIdForUpdate(expiredOffer.getId())
                    .orElse(null);

            if (offer == null) {
                continue;
            }

            if (!"PENDING".equals(offer.getStatus())) {
                continue;
            }

            if (offer.getExpiresAt().isAfter(Instant.now())) {
                continue;
            }

            offer.setStatus("EXPIRED");

            offerRepository.save(offer);
        }
    }
    @Transactional(readOnly = true)
    public List<DispatchOfferResponse> getPendingOffers(
            UUID riderId) {

        return offerRepository
                .findByRiderIdAndStatus(riderId, "PENDING")
                .stream()
                .filter(offer -> offer.getExpiresAt()
                        .isAfter(Instant.now()))
                .map(this::toOfferResponse)
                .toList();
    }

    @Transactional
    public DispatchOfferResponse acceptOffer(
            UUID riderId, UUID offerId) {

        DispatchOffer offer = offerRepository
                .findByIdForUpdate(offerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Offer not found"));

        validateOffer(offer, riderId);

        Order order = orderRepository
                .findByIdForUpdate(offer.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        if (order.getRiderId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order already assigned");
        }

        if (!"READY".equals(String.valueOf(order.getStatus()))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order is not ready");
        }

        Rider rider = riderRepository
                .findByIdForUpdate(riderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rider not found"));

        if (!riderService.isOnline(riderId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Rider is offline");
        }

        if (rider.getActiveOrders() >= rider.getCapacity()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Rider capacity reached");
        }

        if (!offer.getExpiresAt().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Offer has expired");
        }

        order.setRiderId(riderId);

        rider.setActiveOrders(
                rider.getActiveOrders() + 1
        );

        offer.setStatus("ACCEPTED");

        orderRepository.save(order);
        riderRepository.save(rider);
        offerRepository.save(offer);

        jobRepository.findByOrderId(order.getId())
                .ifPresent(job -> {

                    job.setStatus("COMPLETED");
                    job.setLockedAt(null);

                    jobRepository.save(job);
                });

        return toOfferResponse(offer);
    }

    @Transactional
    public DispatchOfferResponse rejectOffer(
            UUID riderId, UUID offerId) {

        DispatchOffer offer = offerRepository
                .findByIdForUpdate(offerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Offer not found"));

        validateOffer(offer, riderId);

        offer.setStatus("REJECTED");

        offerRepository.save(offer);

        jobRepository.findByOrderId(offer.getOrderId())
                .ifPresent(job -> {

                    if ("PENDING".equals(job.getStatus())) {

                        job.setAvailableAt(Instant.now());

                        jobRepository.save(job);
                    }
                });

        return toOfferResponse(offer);
    }

    private void validateOffer(
            DispatchOffer offer, UUID riderId) {

        if (!offer.getRiderId().equals(riderId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This offer belongs to another rider");
        }

        if (!"PENDING".equals(offer.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Offer is no longer pending");
        }

        if (!offer.getExpiresAt().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Offer has expired");
        }
    }

    private DispatchOfferResponse toOfferResponse(
            DispatchOffer offer) {

        return new DispatchOfferResponse(
                offer.getId(),
                offer.getOrderId(),
                offer.getRiderId(),
                offer.getStatus(),
                offer.getCreatedAt(),
                offer.getExpiresAt()
        );
    }
}