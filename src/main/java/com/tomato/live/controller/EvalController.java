package com.tomato.live.controller;

import com.tomato.live.dto.EvalActorsRequest;
import com.tomato.live.service.EvalService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.util.Map;

@ConditionalOnProperty(
        name = "eval.enabled",
        havingValue = "true"
)

@RestController
@RequestMapping("/api/eval")
public class EvalController {

    private final EvalService evalService;

    @Value("${eval.secret}")
    private String evalSecret;

    public EvalController(EvalService evalService) {
        this.evalService = evalService;
    }

    @PostMapping("/actors")
    public Map<String, Object> createActors(
            @RequestHeader(value = "X-Eval-Secret",
                    required = false) String secret,
            @Valid @RequestBody EvalActorsRequest request) {

        if (evalSecret.isBlank() || !evalSecret.equals(secret)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid evaluation secret"
            );
        }

        return evalService.createActors(request);
    }
}