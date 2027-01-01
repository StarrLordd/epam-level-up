package com.example.payment.controller;


import com.example.payment.model.*;
import com.example.payment.service.PaymentService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@Validated
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(

            @RequestHeader("X-Client-Id")
            @NotBlank @Size(max = 100)
            String clientId,

            @RequestHeader("Idempotency-Key")
            @NotBlank @Size(max = 100)
            String key,

            @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response =
                service.createPayment(
                        clientId, key, request);

        return ResponseEntity
                .created(URI.create(
                        "/api/v1/payments/" + response.id()))
                .cacheControl(CacheControl.noStore())
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPayment(

            @PathVariable Long id,

            @RequestHeader("X-Client-Id")
            @NotBlank @Size(max = 100)
            String clientId) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(service.getPayment(id, clientId));
    }
}