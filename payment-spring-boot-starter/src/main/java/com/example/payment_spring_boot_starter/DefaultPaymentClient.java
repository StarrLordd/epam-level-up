package com.example.payment_spring_boot_starter;

public class DefaultPaymentClient implements PaymentClient {
    @Override
    public String processPayment(double amount) {
        return "Default payment processing: " + amount;
    }
}
