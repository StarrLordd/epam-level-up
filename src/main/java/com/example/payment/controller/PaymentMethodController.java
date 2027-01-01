package com.example.payment.controller;


import tools.jackson.databind.ObjectMapper;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/payment-methods")
public class PaymentMethodController {

    private final ObjectMapper objectMapper;

    public PaymentMethodController(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public ResponseEntity<byte[]> getPaymentMethods(
            WebRequest request) throws Exception {

        List<String> methods = List.of(
                "UPI", "CARD", "NET_BANKING");

        byte[] body = objectMapper
                .writeValueAsBytes(methods);

        String hash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                        .digest(body));

        String etag = "\"" + hash + "\"";

        CacheControl cacheControl = CacheControl
                .maxAge(300, TimeUnit.SECONDS)
                .cachePublic();

        if (request.checkNotModified(etag)) {
            return ResponseEntity
                    .status(HttpStatus.NOT_MODIFIED)
                    .eTag(etag)
                    .cacheControl(cacheControl)
                    .build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .eTag(etag)
                .cacheControl(cacheControl)
                .body(body);
    }
}