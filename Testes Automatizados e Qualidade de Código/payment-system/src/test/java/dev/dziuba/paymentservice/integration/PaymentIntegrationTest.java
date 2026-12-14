package dev.dziuba.paymentservice.integration;

import dev.dziuba.paymentservice.paymentservice.PaymentServiceApplication;
import dev.dziuba.paymentservice.paymentservice.model.Payment;
import dev.dziuba.paymentservice.paymentservice.model.enums.PaymentSource;
import dev.dziuba.paymentservice.paymentservice.model.enums.PaymentStatus;
import dev.dziuba.paymentservice.paymentservice.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.util.UUID;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = PaymentServiceApplication.class)
@AutoConfigureMockMvc
class PaymentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    void createPayment() throws Exception {
        String payload = """
                    {
                        "payerId": "f5d19454-ccb0-4de0-be78-b25b8a442464",
                        "paymentSource": "PIX",
                        "amount": 100.50
                    }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.payerId", is("f5d19454-ccb0-4de0-be78-b25b8a442464")))
                .andExpect(jsonPath("$.paymentSource", is(PaymentSource.PIX.name())))
                .andExpect(jsonPath("$.amount", is(100.5)))
                .andExpect(jsonPath("$.status", is(PaymentStatus.PENDING.name())));
    }

    @Test
    void getPaymentId() throws Exception {
        Payment payment = Payment.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(PaymentSource.PIX).amount(new BigDecimal("100.00"))
                .status(PaymentStatus.PENDING)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/payments/{paymentId}", savedPayment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payerId", is(savedPayment.getPayerId().toString())))
                .andExpect(jsonPath("$.paymentSource", is(savedPayment.getPaymentSource().name())))
                .andExpect(jsonPath("$.amount", is(savedPayment.getAmount().doubleValue())))
                .andExpect(jsonPath("$.status", is(savedPayment.getStatus().name())));
    }

    @Test
    void getPaymentIdNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/payments/{paymentId}", 1))
                .andExpect(status().isNotFound());
    }

    @Test
    void getPaymentsByPayerId() throws Exception {
        Payment payment = Payment.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(PaymentSource.PIX).amount(new BigDecimal("100.00"))
                .status(PaymentStatus.PENDING)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/payments/payer/{paymentId}", savedPayment.getPayerId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].payerId", is(savedPayment.getPayerId().toString())))
                .andExpect(jsonPath("$[0].paymentSource", is(savedPayment.getPaymentSource().name())))
                .andExpect(jsonPath("$[0].amount", is(savedPayment.getAmount().doubleValue())))
                .andExpect(jsonPath("$[0].status", is(savedPayment.getStatus().name())));
    }

    @Test
    void getPayments() throws Exception {
        UUID payerId = UUID.randomUUID();
        Payment payment = Payment.builder()
                .payerId(payerId)
                .paymentSource(PaymentSource.PIX).amount(new BigDecimal("100.00"))
                .status(PaymentStatus.PENDING)
                .build();

        paymentRepository.save(payment);

        payment = Payment.builder()
                .payerId(payerId)
                .paymentSource(PaymentSource.DEBIT_CARD).amount(new BigDecimal("150.00"))
                .status(PaymentStatus.PAID)
                .build();

        paymentRepository.save(payment);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].payerId", is(payerId.toString())))
                .andExpect(jsonPath("$[0].paymentSource", is(PaymentSource.PIX.name())))
                .andExpect(jsonPath("$[0].amount", is(100.00)))
                .andExpect(jsonPath("$[0].status", is(PaymentStatus.PENDING.name())))
                .andExpect(jsonPath("$[1].payerId", is(payerId.toString())))
                .andExpect(jsonPath("$[1].paymentSource", is(PaymentSource.DEBIT_CARD.name())))
                .andExpect(jsonPath("$[1].amount", is(150.00)))
                .andExpect(jsonPath("$[1].status", is(PaymentStatus.PAID.name())));
    }

    @Test
    void updatePayment() throws Exception {
        UUID payerId = UUID.randomUUID();
        Payment payment = Payment.builder()
                .payerId(payerId)
                .paymentSource(PaymentSource.PIX).amount(new BigDecimal("100.00"))
                .status(PaymentStatus.PENDING)
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        String payload = """
                    {
                        "status": "PAID"
                    }
                """;

        mockMvc.perform(MockMvcRequestBuilders.put("/api/payments/{paymentId}", payment.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payerId", is(payerId.toString())))
                .andExpect(jsonPath("$.paymentSource", is(savedPayment.getPaymentSource().name())))
                .andExpect(jsonPath("$.amount", is(savedPayment.getAmount().doubleValue())))
                .andExpect(jsonPath("$.status", is(PaymentStatus.PAID.name())));
    }

    @BeforeEach
    void cleanupDataBase() {
        paymentRepository.deleteAll();
    }
}
