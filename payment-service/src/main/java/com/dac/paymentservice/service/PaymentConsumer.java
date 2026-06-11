package com.dac.paymentservice.service;

import com.dac.paymentservice.client.StripeClient;
import com.dac.paymentservice.dto.OrderCreatedEvent;
import com.dac.paymentservice.model.Payment;
import com.dac.paymentservice.model.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import com.stripe.model.PaymentIntent;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentConsumer {
    private final StripeClient stripeClient;
    private final PaymentRepository paymentRepository;

    @KafkaListener(topics = "order-created-events", groupId = "payment-group")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent for order: {}", event.getOrderId());
        try {
            PaymentIntent paymentIntent = stripeClient.createPaymentIntent(
                    event.getAmount(),
                    event.getCurrency(),
                    event.getOrderId()
            );

            Payment payment = Payment.builder()
                    .orderId(event.getOrderId())
                    .customerId(event.getCustomerId())
                    .amount(event.getAmount())
                    .currency(event.getCurrency())
                    .stripePaymentIntentId(paymentIntent.getId())
                    .status(Payment.PaymentStatus.REQUIRES_ACTION)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            paymentRepository.save(payment);
            log.info("Payment record created for order {} with Stripe ID {}", event.getOrderId(), paymentIntent.getId());
        } catch (Exception e) {
            log.error("Error processing payment for order {}: {}", event.getOrderId(), e.getMessage());
            // In a real system, we would publish a payment-failed event to Kafka
        }
    }
}
