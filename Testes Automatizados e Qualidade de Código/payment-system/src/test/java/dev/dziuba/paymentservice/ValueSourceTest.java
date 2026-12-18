package dev.dziuba.paymentservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

public class ValueSourceTest {


    @ParameterizedTest(name = "Can vote with {0} years old")
    @ValueSource(ints = {18, 20, 30, 40, 60, 70})
    void valueSourceTests(int yearsOld) {
         assertThat(canVote(yearsOld)).isTrue();
    }

    public boolean canVote(int yearsOld) {
        return yearsOld >= 18 && yearsOld <= 70;
    }
}
