package com.tomato.live.controller;

import com.tomato.live.dto.DispatchOfferResponse;
import com.tomato.live.service.DispatchService;
import com.tomato.live.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.UUID;
import java.util.Map;

@RestController
@RequestMapping({
        "/api/rider/offers",
        "/api/riders/{id}/offers"
})
public class DispatchOfferController {

    private final DispatchService dispatchService;
    private final UserRepository userRepository;

    public DispatchOfferController(
            DispatchService dispatchService,
            UserRepository userRepository) {

        this.dispatchService = dispatchService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public Map<String, List<DispatchOfferResponse>> getOffers(
            Principal principal,
            @PathVariable(value = "id", required = false) UUID id) {

        UUID riderId = getRiderId(principal);

        validateRider(id, riderId);

        return Map.of(
                "offers",
                dispatchService.getPendingOffers(riderId)
        );
    }

    @PostMapping("/{offerId}/accept")
    public DispatchOfferResponse acceptOffer(
            Principal principal,
            @PathVariable(value = "id", required = false) UUID id,
            @PathVariable UUID offerId) {

        UUID riderId = getRiderId(principal);

        validateRider(id, riderId);

        return dispatchService.acceptOffer(riderId, offerId);
    }

    @PostMapping("/{offerId}/reject")
    public DispatchOfferResponse rejectOffer(
            Principal principal,
            @PathVariable(value = "id", required = false) UUID id,
            @PathVariable UUID offerId) {

        UUID riderId = getRiderId(principal);

        validateRider(id, riderId);

        return dispatchService.rejectOffer(riderId, offerId);
    }

    private UUID getRiderId(Principal principal) {

        return userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rider not found"
                        ))
                .getId();
    }
    private void validateRider(UUID id, UUID riderId) {

        if (id != null && !id.equals(riderId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }
    }
}