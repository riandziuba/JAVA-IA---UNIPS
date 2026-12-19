package dev.dziuba.paymentservice;

import net.datafaker.Faker;
import org.junit.jupiter.api.Test;

import java.util.Locale;

public class DataFakerExampleTest {
    @Test
    void examplesDataFaker() {
        Faker faker = new Faker(new Locale("pt-BR"));

        String name = faker.name().fullName();
        String address = faker.address().fullAddress();
        String cpf = faker.cpf().valid(true);
        String username = faker.credentials().username();
        String password = faker.credentials().password(12, 24);

        System.out.println(name);
        System.out.println(address);
        System.out.println(cpf);
        System.out.println(username);
        System.out.println(password);
    }
}
