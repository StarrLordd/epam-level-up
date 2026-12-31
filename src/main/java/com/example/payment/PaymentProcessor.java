package com.example.payment;

import com.example.payment.adapter.PaymentProvider;
import com.example.payment.domain.PaymentMethod;

public class PaymentProcessor {
    private final PaymentProvider provider;
    public PaymentProcessor(PaymentProvider provider) {
        this.provider = provider;
    }

    public String execute(PaymentMethod paymentMethod) {
        return provider.process(paymentMethod);
    }
}
