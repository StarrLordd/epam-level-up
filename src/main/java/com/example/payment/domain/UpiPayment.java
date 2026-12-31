package com.example.payment.domain;

public record UpiPayment(String upiId, double amount) implements PaymentMethod {
}
