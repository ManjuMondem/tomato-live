package com.tomato.live.controller;

import com.tomato.live.dto.SupportRequest;
import com.tomato.live.dto.SupportResponse;
import com.tomato.live.service.SupportService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/ask")
    public SupportResponse ask(
            @Valid @RequestBody SupportRequest request,
            Principal principal) {

        return supportService.ask(
                principal.getName(),
                request
        );
    }
}