package com.example.payment.service;


import com.example.payment.model.*;
import com.example.payment.entity.Payment;
import com.example.payment.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class PaymentService {

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PaymentResponse createPayment(
            String clientId,
            String key,
            PaymentRequest request) {

        String hash = generateHash(request);

        repository.insertIfAbsent(
                clientId,
                key,
                hash,
                request.amount(),
                request.currency());

        Payment payment = repository
                .findByClientIdAndIdempotencyKey(
                        clientId, key)
                .orElseThrow();

        if (!payment.getRequestHash().equals(hash)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Idempotency key already used "
                            + "with a different request");
        }

        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(
            Long id, String clientId) {

        Payment payment = repository
                .findByIdAndClientId(id, clientId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Payment not found"));

        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getCreatedAt());
    }

    private String generateHash(PaymentRequest request) {

        String payload = request.amount()
                .stripTrailingZeros()
                .toPlainString()
                + "|" + request.currency();

        try {
            byte[] hash = MessageDigest
                    .getInstance("SHA-256")
                    .digest(payload.getBytes(
                            StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}