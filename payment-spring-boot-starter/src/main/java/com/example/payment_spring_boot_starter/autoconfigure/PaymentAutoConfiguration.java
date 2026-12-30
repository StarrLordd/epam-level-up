package com.example.payment_spring_boot_starter.autoconfigure;

import com.example.payment_spring_boot_starter.DefaultPaymentClient;
import com.example.payment_spring_boot_starter.PaymentClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnProperty(
        prefix = "payment",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class PaymentAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(PaymentClient.class)
    public PaymentClient paymentClient() {
        return new DefaultPaymentClient();
    }
}
