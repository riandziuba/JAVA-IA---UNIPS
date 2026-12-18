package dev.dziuba.paymentservice.unit;


import dev.dziuba.paymentservice.paymentservice.exceptions.PaymentLimitException;
import dev.dziuba.paymentservice.paymentservice.validator.PaymentLimitValidator;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

public class PaymentLimitValidatorTest {

    @Test
    void shouldBeWithinLimit() {
        BigDecimal amount = new BigDecimal("500.00");

        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(amount);

        Assertions.assertThat(isWithinLimit).isTrue();
    }

    @Test
    void shouldNotAcceptNull() {
        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(null);

        Assertions.assertThat(isWithinLimit).isFalse();
    }

    @Test
    void shouldNotAcceptGreaterThanLimit() {
        BigDecimal amount = new BigDecimal("2001.00");

        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(amount);

        Assertions.assertThat(isWithinLimit).isFalse();
    }

    @Test
    void shouldNotAcceptZeroAmount() {
        Assertions.assertThatThrownBy(() -> PaymentLimitValidator.isWithinLimit(BigDecimal.ZERO))
                .isInstanceOf(PaymentLimitException.class)
                .hasMessage("Amount must be greater than zero");
    }

    @Test
    void shouldNotAcceptNegativeAmount() {
        BigDecimal amount = new BigDecimal("-5");

        Assertions.assertThatThrownBy(() -> PaymentLimitValidator.isWithinLimit(amount))
                .isInstanceOf(PaymentLimitException.class)
                .hasMessage("Amount must be greater than zero");
    }

    @Test
    void shouldBeWithinLimitBaseMinusOne() {
        BigDecimal amount = new BigDecimal("1999.99");

        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(amount);

        Assertions.assertThat(isWithinLimit).isTrue();
    }

    @Test
    void shouldBeWithinLimitExactBaseValue() {
        BigDecimal amount = new BigDecimal("2000.00");

        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(amount);

        Assertions.assertThat(isWithinLimit).isTrue();
    }

    @Test
    void shouldNotAcceptGreaterThanLimitBasePlusOne() {
        BigDecimal amount = new BigDecimal("2000.01");

        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(amount);

        Assertions.assertThat(isWithinLimit).isFalse();
    }

    @ParameterizedTest
    @MethodSource("edgeCasesForLimit")
    void shouldBeWithOutLimitEdgeCases(BigDecimal edgeCase) {
        Assertions.assertThat(PaymentLimitValidator.isWithinLimit(edgeCase)).isFalse();
    }

    @ParameterizedTest
    @MethodSource("happyPathForLimit")
    void shouldBeWithinLimitEdgeCases(BigDecimal edgeCase) {
        Assertions.assertThat(PaymentLimitValidator.isWithinLimit(edgeCase)).isTrue();
    }


    public static Stream<BigDecimal> edgeCasesForLimit() {
        return Stream.of(
                new BigDecimal("2000.01"),
                new BigDecimal("3500.00")
        );
    }

    public static Stream<BigDecimal> happyPathForLimit() {
        return Stream.of(
                new BigDecimal("0.01"),
                new BigDecimal("1999.99"),
                new BigDecimal("2000.00")
        );
    }
}
