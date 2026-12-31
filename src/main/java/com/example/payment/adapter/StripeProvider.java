package com.example.payment.adapter;

import com.example.payment.domain.PaymentMethod;

public class StripeProvider implements PaymentProvider {
    @Override
    public String getProviderName() {
        return "Stripe";
    }

    @Override
    public String process(PaymentMethod paymentMethod) {
        return "Stripe Processed: " + paymentMethod.amount();
    }


}
