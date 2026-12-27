package com.tomato.live.controller;

import com.tomato.live.dto.RiderLocationRequest;
import com.tomato.live.dto.RiderStatusRequest;
import com.tomato.live.dto.RiderResponse;
import com.tomato.live.service.RiderService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/rider")
public class RiderController {

    private final RiderService riderService;

    public RiderController(RiderService riderService) {
        this.riderService = riderService;
    }

    @GetMapping("/profile")
    public RiderResponse getProfile(Principal principal) {

        return riderService.getProfile(
                principal.getName()
        );
    }

    @PutMapping("/location")
    public RiderResponse updateLocation(
            Principal principal,
            @Valid @RequestBody RiderLocationRequest request) {

        return riderService.updateLocation(
                principal.getName(),
                request
        );
    }

    @PutMapping("/status")
    public RiderResponse updateStatus(
            Principal principal,
            @Valid @RequestBody RiderStatusRequest request) {

        return riderService.updateStatus(
                principal.getName(),
                request
        );
    }
}