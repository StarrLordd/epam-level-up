package com.example.payment.domain;

public sealed interface PaymentMethod permits CardPayment, UpiPayment, WalletPayment{
    double amount();
}
