package com.example.payment.service;

import com.example.payment.domain.CardPayment;
import com.example.payment.domain.PaymentMethod;
import com.example.payment.domain.UpiPayment;
import com.example.payment.domain.WalletPayment;

public class PaymentService {
    public String processPayment(PaymentMethod paymentMethod) {
        return switch (paymentMethod){
            case CardPayment card -> "Processing Card Payment: "+card.amount();
            case WalletPayment wallet -> "Processing Wallet Payment:  "+wallet.amount();
            case UpiPayment upi -> "Processing Upi Payment:  "+upi.amount();
        };
    }
}
