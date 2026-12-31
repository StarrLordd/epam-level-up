package com.example.payment.domain;

public record CardPayment(String cardToken, double amount) implements PaymentMethod {
}
