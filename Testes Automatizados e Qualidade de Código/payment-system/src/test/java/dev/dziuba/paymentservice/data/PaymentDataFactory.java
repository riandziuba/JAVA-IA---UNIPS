package dev.dziuba.paymentservice.data;

import dev.dziuba.paymentservice.paymentservice.dto.PaymentRequest;
import dev.dziuba.paymentservice.paymentservice.model.enums.PaymentSource;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
public class PaymentDataFactory {

    private final static Faker faker = new Faker();

    private PaymentDataFactory() {}

    public static PaymentRequest validPaymentRequest() {
        PaymentRequest paymentRequest = basePaymentRequest();
        log.info("Valid Payment Request: {}", paymentRequest);
        return paymentRequest;
    }

    public static PaymentRequest invalidPaymentRequest() {
        PaymentRequest paymentRequest = basePaymentRequest();

        paymentRequest.setAmount(new BigDecimal("30000.00"));

        log.info("Invalid Payment Request: {}", paymentRequest);
        return paymentRequest;
    }

    private static PaymentRequest basePaymentRequest() {
        return PaymentRequest.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(faker.options().option(PaymentSource.class))
                .amount(BigDecimal.valueOf(faker.number().numberBetween(1, 2000)))
                .build();
    }
}
