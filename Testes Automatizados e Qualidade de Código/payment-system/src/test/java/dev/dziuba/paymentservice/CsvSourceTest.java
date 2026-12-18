package dev.dziuba.paymentservice;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class CsvSourceTest {

    private static final String MAX_PRICE = "30";

    @ParameterizedTest(name = "O {0} é tem o a valor {1} e é menor que o valor máximo")
    @CsvSource({
            "Micro SD card 16gb, 6.09",
            "JBL Go, 22.27",
            "iPad Air Case, 14.99"
    })
    void productBelowMaxPrice(String productName, BigDecimal value) {
        assertThat(productName).isNotEmpty();
        assertThat(value).isLessThanOrEqualTo(new BigDecimal(MAX_PRICE));
    }
}
