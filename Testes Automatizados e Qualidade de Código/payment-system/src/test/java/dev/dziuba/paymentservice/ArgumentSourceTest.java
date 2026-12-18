package dev.dziuba.paymentservice;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;

public class ArgumentSourceTest {

    @ParameterizedTest
    @ArgumentsSource(PersonArgumentSourceData.class)
    void canVoteTest(Person person, String result) {
        Assertions.assertThat(person.getName()).startsWith("J");

        Assertions.assertThat(person.getYearsOld()).isLessThanOrEqualTo(70).isGreaterThanOrEqualTo(18);
        Assertions.assertThat(result).isEqualTo("Pode votar");
    }
}
