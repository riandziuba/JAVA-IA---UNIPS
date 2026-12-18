package dev.dziuba.paymentservice;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

public class MethodSourceTest {

    @ParameterizedTest
    @MethodSource("valueSources")
    void canVoteTest(int yearsOld, String result) {
        Assertions.assertThat(yearsOld).isLessThanOrEqualTo(70).isGreaterThanOrEqualTo(18);
        Assertions.assertThat(result).isEqualTo("Pode votar");
    }


    static Stream<Arguments> valueSources() {
        return Stream.of(
            Arguments.arguments(18, "Pode votar"),
            Arguments.arguments(70, "Pode votar")
        );
    }
}
