package com.example.payment.adapter;

import com.example.payment.domain.PaymentMethod;

public class PayPalProvider implements PaymentProvider {
    @Override
    public String getProviderName() {
        return "PayPal";
    }

    @Override
    public String process(PaymentMethod paymentMethod) {
        return "PayPal Processed: " + paymentMethod.amount();
    }

}
