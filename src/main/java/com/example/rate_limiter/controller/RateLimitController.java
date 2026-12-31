package com.example.rate_limiter.controller;

import com.example.rate_limiter.config.RateLimitConfig;
import com.example.rate_limiter.service.SemaphoreService;
import com.example.rate_limiter.service.TokenBucketService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.Semaphore;


@RestController
@RequestMapping("/api")
public class RateLimitController {
    private final TokenBucketService tokenBucketService;
    private final SemaphoreService semaphoreService;
    private final RateLimitConfig rateLimitConfig;

    @Value("${instance.id}")
    private String instanceId;

    public RateLimitController(TokenBucketService tokenBucketService, SemaphoreService semaphoreService, RateLimitConfig rateLimitConfig) {
        this.tokenBucketService = tokenBucketService;
        this.semaphoreService = semaphoreService;
        this.rateLimitConfig = rateLimitConfig;
    }

    @GetMapping("/token-bucket")
    public ResponseEntity<?> getTokenBucket(
            @RequestHeader(value="X-API-Key",required = false) String clientId
    ){
        if(clientId == null || !rateLimitConfig.getClients().containsKey(clientId)){
            return ResponseEntity.status(401).body("Invalid API Key");
        }

        try{
            var result=tokenBucketService.tryConsume(clientId);

            if(!result.allowed()){
                return ResponseEntity.status(429)
                        .header("Retry-After",String.valueOf(result.retryAfter()))
                        .header("X-Instance-Id", instanceId)
                        .header("X-RateLimit-Remaining", "0")
                        .body(Map.of(
                                "message", "Rate limit exceeded",
                                "client", clientId
                        ));
            }
            return ResponseEntity.ok()
                    .header("X-Instance-Id", instanceId)
                    .header("X-RateLimit-Remaining",
                            String.valueOf(result.remainingTokens()))
                    .body(Map.of(
                            "message", "Request accepted",
                            "client", clientId,
                            "instance", instanceId
                    ));
        }catch (DataAccessException | IllegalStateException ex) {
            return ResponseEntity.status(503)
                    .header("X-Instance-Id", instanceId)
                    .body("Rate limiter unavailable");
        }
    }

    @GetMapping("/semaphore")
    public ResponseEntity<?> semaphore(
            @RequestHeader(
                    value = "X-API-Key",
                    required = false
            ) String clientId)
            throws InterruptedException {

        if (clientId == null ||
                !rateLimitConfig.getClients().containsKey(clientId)) {
            return ResponseEntity.status(401)
                    .body("Invalid API key");
        }

        boolean allowed = semaphoreService.processRequest();

        if (!allowed) {
            return ResponseEntity.status(429)
                    .header("X-Instance-Id", instanceId)
                    .body("Concurrency limit exceeded");
        }

        return ResponseEntity.ok()
                .header("X-Instance-Id", instanceId)
                .body(Map.of(
                        "message", "Processing completed",
                        "client", clientId,
                        "instance", instanceId
                ));
    }
}
