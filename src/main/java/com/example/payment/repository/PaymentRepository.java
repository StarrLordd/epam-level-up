package com.example.payment.repository;

import com.example.payment.entity.Payment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    Optional<Payment> findByClientIdAndIdempotencyKey(
            String clientId,
            String idempotencyKey);

    Optional<Payment> findByIdAndClientId(
            Long id,
            String clientId);

    @Modifying
    @Query(value = """
        INSERT INTO payments (
            client_id,
            idempotency_key,
            request_hash,
            amount,
            currency,
            status
        )
        VALUES (
            :clientId,
            :key,
            :hash,
            :amount,
            :currency,
            'CREATED'
        )
        ON DUPLICATE KEY UPDATE id = id
        """, nativeQuery = true)
    void insertIfAbsent(
            @Param("clientId") String clientId,
            @Param("key") String key,
            @Param("hash") String hash,
            @Param("amount") BigDecimal amount,
            @Param("currency") String currency);
}