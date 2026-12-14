package dev.dziuba.paymentservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.dziuba.paymentservice.paymentservice.PaymentServiceApplication;
import dev.dziuba.paymentservice.paymentservice.dto.PaymentRequest;
import dev.dziuba.paymentservice.paymentservice.dto.PaymentResponse;
import dev.dziuba.paymentservice.paymentservice.dto.PaymentUpdateRequest;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = PaymentServiceApplication.class)
@AutoConfigureMockMvc
@Testcontainers
class PaymentIntegrationWithoutProfileTest {

    @Container
    private static final MySQLContainer<?> MYSQL_CONTAINER = new MySQLContainer<>("mysql:9.2.0");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void createPayment() throws Exception {
        var paymentRequest = PaymentRequest.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(PaymentSource.PIX)
                .amount(new BigDecimal("100.50"))
                .build();

        String responseInJson = mockMvc.perform(MockMvcRequestBuilders.post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(paymentRequest)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();

        PaymentResponse paymentResponse = mapper.readValue(responseInJson, PaymentResponse.class);
        assertThat(paymentResponse).isNotNull();
        assertThat(paymentResponse.getId()).isNotNull();
        assertThat(paymentResponse.getPaymentSource()).isEqualTo(paymentRequest.getPaymentSource());
        assertThat(paymentResponse.getAmount()).isEqualTo(paymentRequest.getAmount());
        assertThat(paymentResponse.getPayerId()).isEqualTo(paymentRequest.getPayerId());
        assertThat(paymentResponse.getStatus()).isEqualTo(PaymentStatus.PENDING);
    }

    @Test
    void getPaymentId() throws Exception {
        Payment payment = Payment.builder()
                .payerId(UUID.randomUUID())
                .paymentSource(PaymentSource.PIX).amount(new BigDecimal("100.00"))
                .status(PaymentStatus.PENDING)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        String responseInJson = mockMvc.perform(MockMvcRequestBuilders.get("/api/payments/{paymentId}", savedPayment.getId()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        PaymentResponse paymentResponse = mapper.readValue(responseInJson, PaymentResponse.class);

        assertThat(paymentResponse.getId()).isNotNull();
        assertThat(paymentResponse.getPayerId()).isEqualTo(savedPayment.getPayerId());
        assertThat(paymentResponse.getStatus()).isEqualTo(savedPayment.getStatus());
        assertThat(paymentResponse.getAmount()).isEqualTo(savedPayment.getAmount());
        assertThat(paymentResponse.getPaymentSource()).isEqualTo(savedPayment.getPaymentSource());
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

        String responseInJson = mockMvc.perform(MockMvcRequestBuilders.get("/api/payments/payer/{paymentId}", savedPayment.getPayerId()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<PaymentResponse> payersPayments = mapper.readValue(responseInJson, mapper.getTypeFactory().constructCollectionType(List.class, PaymentResponse.class));

        assertThat(payersPayments).isNotEmpty();
        assertThat(payersPayments.size()).isEqualTo(1);
        assertThat(payersPayments.getFirst().getPayerId()).isEqualTo(savedPayment.getPayerId());
        assertThat(payersPayments.getFirst().getStatus()).isEqualTo(savedPayment.getStatus());
        assertThat(payersPayments.getFirst().getAmount()).isEqualTo(savedPayment.getAmount());
        assertThat(payersPayments.getFirst().getPaymentSource()).isEqualTo(savedPayment.getPaymentSource());
    }

    @Test
    void getPayments() throws Exception {
        List<Payment> paymentRequests = new ArrayList<>();
        UUID payerId = UUID.randomUUID();
        Payment payment = Payment.builder()
                .payerId(payerId)
                .paymentSource(PaymentSource.PIX).amount(new BigDecimal("100.00"))
                .status(PaymentStatus.PENDING)
                .build();

        paymentRequests.add(paymentRepository.save(payment));

        payment = Payment.builder()
                .payerId(payerId)
                .paymentSource(PaymentSource.DEBIT_CARD).amount(new BigDecimal("150.00"))
                .status(PaymentStatus.PAID)
                .build();

        paymentRequests.add(paymentRepository.save(payment));

        String responseInJson = mockMvc.perform(MockMvcRequestBuilders.get("/api/payments"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        List<PaymentResponse> paymentsResponse = mapper.readValue(responseInJson, mapper.getTypeFactory().constructCollectionType(List.class, PaymentResponse.class));
        assertThat(paymentsResponse).isNotEmpty();
        assertThat(paymentsResponse.size()).isEqualTo(2);
        assertThat(paymentsResponse.getFirst().getPayerId()).isEqualTo(paymentRequests.getFirst().getPayerId());
        assertThat(paymentsResponse.getFirst().getStatus()).isEqualTo(paymentRequests.getFirst().getStatus());
        assertThat(paymentsResponse.getFirst().getAmount()).isEqualTo(paymentRequests.getFirst().getAmount());
        assertThat(paymentsResponse.getFirst().getPaymentSource()).isEqualTo(paymentRequests.getFirst().getPaymentSource());
        assertThat(paymentsResponse.getLast().getPayerId()).isEqualTo(paymentRequests.getLast().getPayerId());
        assertThat(paymentsResponse.getLast().getStatus()).isEqualTo(paymentRequests.getLast().getStatus());
        assertThat(paymentsResponse.getLast().getAmount()).isEqualTo(paymentRequests.getLast().getAmount());
        assertThat(paymentsResponse.getLast().getPaymentSource()).isEqualTo(paymentRequests.getLast().getPaymentSource());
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
        PaymentUpdateRequest updateRequest = PaymentUpdateRequest.builder().status(PaymentStatus.PAID).build();

        String responseInJson = mockMvc.perform(MockMvcRequestBuilders.put("/api/payments/{paymentId}", payment.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        PaymentResponse paymentResponse = mapper.readValue(responseInJson, PaymentResponse.class);
        assertThat(paymentResponse.getPayerId()).isEqualTo(savedPayment.getPayerId());
        assertThat(paymentResponse.getPaymentSource()).isEqualTo(savedPayment.getPaymentSource());
        assertThat(paymentResponse.getAmount()).isEqualTo(savedPayment.getAmount());
        assertThat(paymentResponse.getStatus()).isEqualTo(PaymentStatus.PAID);
    }

    @BeforeEach
    void cleanupDataBase() {
        paymentRepository.deleteAll();
    }
}
