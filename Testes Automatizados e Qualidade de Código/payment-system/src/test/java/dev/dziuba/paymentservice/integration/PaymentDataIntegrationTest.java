package dev.dziuba.paymentservice.integration;

import dev.dziuba.paymentservice.paymentservice.PaymentServiceApplication;
import dev.dziuba.paymentservice.paymentservice.model.Payment;
import dev.dziuba.paymentservice.paymentservice.model.enums.PaymentSource;
import dev.dziuba.paymentservice.paymentservice.model.enums.PaymentStatus;
import dev.dziuba.paymentservice.paymentservice.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ContextConfiguration(classes = PaymentServiceApplication.class)
public class PaymentDataIntegrationTest {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void shouldSumDailyPaymentsByPayerId() {
        UUID payerId = UUID.randomUUID();
        Payment payment = Payment.builder().
                payerId(payerId)
                .paymentSource(PaymentSource.PIX)
                .amount(new BigDecimal("100.50"))
                .status(PaymentStatus.PENDING)
                .build();
        paymentRepository.save(payment);

        Payment secondPayment = Payment.builder().
                payerId(payerId)
                .paymentSource(PaymentSource.PIX)
                .amount(new BigDecimal("99.50"))
                .status(PaymentStatus.PENDING)
                .build();

        paymentRepository.save(secondPayment);

        LocalDate today = LocalDate.now();
        LocalDateTime startOfTheDay = today.atStartOfDay();
        LocalDateTime endOfTheDay = today.plusDays(1).atStartOfDay();
        BigDecimal total = paymentRepository.sumPaymentsByPayerIdAndDate(payerId, startOfTheDay, endOfTheDay);

        assertThat(total).isEqualTo(new BigDecimal("200.00"));
    }

    @Test
    void shouldNotSumDailyPaymentsByPayerId() {
        UUID payerId = UUID.randomUUID();
        Payment payment = Payment.builder().
                payerId(payerId)
                .paymentSource(PaymentSource.PIX)
                .amount(new BigDecimal("100.50"))
                .status(PaymentStatus.PENDING)
                .build();
        paymentRepository.save(payment);

        Payment secondPayment = Payment.builder().
                payerId(payerId)
                .paymentSource(PaymentSource.PIX)
                .amount(new BigDecimal("99.50"))
                .status(PaymentStatus.PENDING)
                .build();

        paymentRepository.save(secondPayment);
        testEntityManager.flush();

        LocalDate today = LocalDate.now();
        LocalDateTime startOfTheDay = today.atStartOfDay();
        LocalDateTime endOfTheDay = today.plusDays(1).atStartOfDay();
        LocalDateTime yesterday = startOfTheDay.minusDays(1).plusHours(10);

        testEntityManager.getEntityManager()
                .createQuery("UPDATE Payment payment SET payment.createdAt= :created_at WHERE payment.id = :paymentId")
                .setParameter("created_at", yesterday)
                .setParameter("paymentId", payment.getId())
                .executeUpdate();
        testEntityManager.clear();

        BigDecimal total = paymentRepository.sumPaymentsByPayerIdAndDate(payerId, startOfTheDay, endOfTheDay);

        assertThat(total).isEqualTo(new BigDecimal("99.50"));
    }

    @Test
    void shouldReturnEmptyListForNotExistingPayer() {
        List<Payment> payments = paymentRepository.findAllByPayerId(UUID.randomUUID());

        assertThat(payments).isEmpty();
    }
}
