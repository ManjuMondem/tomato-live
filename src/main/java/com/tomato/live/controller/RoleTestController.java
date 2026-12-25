package com.tomato.live.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoleTestController {

    @GetMapping("/api/customer/test")
    public String customerTest() {
        return "Customer access granted";
    }

    @GetMapping("/api/restaurant/test")
    public String restaurantTest() {
        return "Restaurant access granted";
    }

    @GetMapping("/api/rider/test")
    public String riderTest() {
        return "Rider access granted";
    }

    @GetMapping("/api/admin/test")
    public String adminTest() {
        return "Admin access granted";
    }
}