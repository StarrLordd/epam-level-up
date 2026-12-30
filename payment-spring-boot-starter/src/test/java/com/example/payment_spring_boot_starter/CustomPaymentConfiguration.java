package com.example.payment_spring_boot_starter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class CustomPaymentConfiguration {

    @Bean
    public PaymentClient customPaymentClient() {
        return amount ->
                "Custom payment processing: " + amount;
    }
}