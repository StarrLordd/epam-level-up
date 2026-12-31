package com.example.payment.adapter;

import com.example.payment.domain.PaymentMethod;

public class RazorpayProvider implements PaymentProvider {
    @Override
    public String getProviderName() {
        return "Razorpay Provider";
    }

    @Override
    public String process(PaymentMethod paymentMethod) {
        return "RazorPay Processed: " + paymentMethod.amount();
    }
}
