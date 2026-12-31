package com.example.payment.adapter;

import com.example.payment.domain.PaymentMethod;

public interface PaymentProvider {
    String getProviderName();
    String process(PaymentMethod paymentMethod);
}
