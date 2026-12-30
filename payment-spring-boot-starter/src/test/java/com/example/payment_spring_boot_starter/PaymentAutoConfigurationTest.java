package com.example.payment_spring_boot_starter;

import com.example.payment_spring_boot_starter.autoconfigure.PaymentAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PaymentAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withConfiguration(
                            AutoConfigurations.of(PaymentAutoConfiguration.class)
                    );

    @Test
    void shouldLoadDefaultPaymentClient() {

        contextRunner.run(context -> {

            assertThat(context)
                    .hasNotFailed()
                    .hasSingleBean(PaymentClient.class);

            PaymentClient paymentClient =
                    context.getBean(PaymentClient.class);

            assertThat(paymentClient)
                    .isInstanceOf(DefaultPaymentClient.class);

            assertThat(paymentClient.processPayment(1000))
                    .isEqualTo("Default payment processing: 1000.0");
        });

    }

    @Test
    void shouldSkipDefaultWhenCustomBeanExists() {

        contextRunner
                .withUserConfiguration(
                        CustomPaymentConfiguration.class
                )
                .run(context -> {

                    assertThat(context)
                            .hasSingleBean(PaymentClient.class);

                    assertThat(context)
                            .hasBean("customPaymentClient");

                    assertThat(context)
                            .doesNotHaveBean("paymentClient");

                    assertThat(context.getBean(PaymentClient.class)
                            .processPayment(1000))
                            .isEqualTo("Custom payment processing: 1000.0");
                });
    }

    @Test
    void shouldDisablePaymentClientWhenPropertyIsFalse() {

        contextRunner
                .withPropertyValues("payment.enabled=false")
                .run(context -> {

                    assertThat(context)
                            .hasNotFailed();

                    assertThat(context)
                            .doesNotHaveBean(PaymentClient.class);
                });
    }

}