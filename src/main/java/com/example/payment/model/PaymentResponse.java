package com.example.payment.model;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        BigDecimal amount,
        String currency,
        String status,
        Instant createdAt
) {}