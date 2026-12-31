package com.example.payment.domain;

public record WalletPayment(String wallertId, double amount) implements PaymentMethod {
}
