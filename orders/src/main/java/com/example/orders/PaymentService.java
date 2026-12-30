package com.example.orders;

import com.example.payment_spring_boot_starter.PaymentClient;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final PaymentClient paymentClient;

    public PaymentService(PaymentClient paymentClient) {
        this.paymentClient = paymentClient;
    }

    public String makePayment(double amount) {
        return (String) paymentClient.processPayment(amount);
    }
}
