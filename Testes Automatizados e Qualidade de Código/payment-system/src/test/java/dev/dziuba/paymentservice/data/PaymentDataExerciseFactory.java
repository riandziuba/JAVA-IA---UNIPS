package dev.dziuba.paymentservice.data;

import dev.dziuba.paymentservice.paymentservice.dto.PaymentRequest;
import dev.dziuba.paymentservice.paymentservice.model.Payment;
import dev.dziuba.paymentservice.paymentservice.model.enums.PaymentSource;
import dev.dziuba.paymentservice.paymentservice.model.enums.PaymentStatus;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
public class PaymentDataExerciseFactory {

    private final static Faker faker = new Faker();
    private static final long MIN_VALID = 1L;
    private static final long MIN_INVALID = 2001L;
    private static final long MAX_VALID = 2000L;
    private static final long MAX_INVALID = 5000L;
    private static final int DECIMALS = 2;

    private PaymentDataExerciseFactory() {}

    public static PaymentRequest validPaymentRequest() {
        PaymentRequest paymentRequest = basePaymentRequest();
        log.info("Valid Payment Request: {}", paymentRequest);
        return paymentRequest;
    }

    public static PaymentRequest invalidPaymentRequest() {
        PaymentRequest paymentRequest = basePaymentRequest();

        paymentRequest.setAmount(BigDecimal.valueOf(faker.number().randomDouble(DECIMALS, MIN_INVALID, MAX_INVALID)));

        log.info("Invalid Payment Request: {}", paymentRequest);
        return paymentRequest;
    }

    public static Payment validPayment() {
        var payment = Payment.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(faker.options().option(PaymentSource.class))
                .amount(BigDecimal.valueOf(faker.number().randomDouble(DECIMALS, MIN_VALID, MAX_VALID)))
                .status(PaymentStatus.PENDING)
                .build();
        log.info("Valid Payment Request: {}", payment);
        return payment;
    }

    public static Payment validPaymentWithPayerId(UUID payerId) {
        var payment = Payment.builder()
                .payerId(payerId)
                .paymentSource(faker.options().option(PaymentSource.class))
                .amount(BigDecimal.valueOf(faker.number().randomDouble(DECIMALS, MIN_VALID, MAX_VALID)))
                .status(PaymentStatus.PENDING)
                .build();
        log.info("Valid Payment Request: {}", payment);
        return payment;
    }

    private static PaymentRequest basePaymentRequest() {
        return PaymentRequest.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(faker.options().option(PaymentSource.class))
                .amount(BigDecimal.valueOf(faker.number().randomDouble(DECIMALS, MIN_VALID, MAX_VALID)))
                .build();
    }
}
