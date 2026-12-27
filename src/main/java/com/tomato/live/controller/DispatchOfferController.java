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

@RestController
@RequestMapping("/api/rider/offers")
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
    public List<DispatchOfferResponse> getOffers(
            Principal principal) {

        return dispatchService.getPendingOffers(
                getRiderId(principal)
        );
    }

    @PostMapping("/{offerId}/accept")
    public DispatchOfferResponse acceptOffer(
            Principal principal,
            @PathVariable UUID offerId) {

        return dispatchService.acceptOffer(
                getRiderId(principal),
                offerId
        );
    }

    @PostMapping("/{offerId}/reject")
    public DispatchOfferResponse rejectOffer(
            Principal principal,
            @PathVariable UUID offerId) {

        return dispatchService.rejectOffer(
                getRiderId(principal),
                offerId
        );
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
}