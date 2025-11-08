package com.example.ratelimiter.controller;

import com.example.ratelimiter.service.RateLimiterService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class RateLimiterController {
    private final RateLimiterService rateLimiterService;
    public RateLimiterController(RateLimiterService rateLimiterService) {
        this.rateLimiterService=rateLimiterService;
    }
    @GetMapping("/request")
    public String handleRequest(@RequestParam String userId) {
        boolean allowed = rateLimiterService.allowRequest(userId);
        return allowed ? "Request allowed" : "Too many requests. Try later.";
    }
}
