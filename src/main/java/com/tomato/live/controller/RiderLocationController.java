package com.tomato.live.controller;

import com.tomato.live.dto.RiderLocationRequest;
import com.tomato.live.dto.RiderResponse;
import com.tomato.live.service.RiderService;
import com.tomato.live.repository.UserRepository;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/riders")
public class RiderLocationController {

    private final RiderService riderService;
    private final UserRepository userRepository;

    public RiderLocationController(
            RiderService riderService,
            UserRepository userRepository) {
        this.riderService = riderService;
        this.userRepository = userRepository;
    }

    @PostMapping("/{id}/location")
    public RiderResponse updateLocation(
            Principal principal,
            @PathVariable UUID id,
            @Valid @RequestBody RiderLocationRequest request) {

        var user = userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED));

        if (!user.getId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cannot update another rider's location");
        }

        return riderService.updateLocation(
                principal.getName(),
                request
        );
    }
}