package com.example.rate_limiter.config;

public record ClientConfig(
        int capacity,
        int refillRate
) {
}
