package com.dac.paymentservice.service;

import com.dac.paymentservice.client.StripeClient;
import com.dac.paymentservice.dto.OrderCreatedEvent;
import com.dac.paymentservice.model.Payment;
import com.dac.paymentservice.model.PaymentRepository;
import com.stripe.model.PaymentIntent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentConsumerTest {

    @Mock
    private StripeClient stripeClient;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentConsumer paymentConsumer;

    @Captor
    private ArgumentCaptor<Payment> paymentCaptor;

    @Test
    void handleOrderCreated_createsPaymentRecordWithStripeIntent() throws Exception {
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId("order-123")
                .customerId("cust-123")
                .amount(new BigDecimal("99.99"))
                .currency("usd")
                .timestamp(LocalDateTime.now())
                .build();

        PaymentIntent intent = org.mockito.Mockito.mock(PaymentIntent.class);
        when(intent.getId()).thenReturn("pi_123");
        when(stripeClient.createPaymentIntent(event.getAmount(), event.getCurrency(), event.getOrderId()))
                .thenReturn(intent);

        paymentConsumer.handleOrderCreated(event);

        verify(paymentRepository).save(paymentCaptor.capture());

        Payment saved = paymentCaptor.getValue();
        assertThat(saved.getOrderId()).isEqualTo("order-123");
        assertThat(saved.getCustomerId()).isEqualTo("cust-123");
        assertThat(saved.getAmount()).isEqualByComparingTo("99.99");
        assertThat(saved.getCurrency()).isEqualTo("usd");
        assertThat(saved.getStripePaymentIntentId()).isEqualTo("pi_123");
        assertThat(saved.getStatus()).isEqualTo(Payment.PaymentStatus.REQUIRES_ACTION);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }
}
