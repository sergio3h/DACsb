package com.dac.paymentservice.controller;

import com.dac.paymentservice.model.Payment;
import com.dac.paymentservice.model.PaymentRepository;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/payments/webhook")
@Slf4j
@RequiredArgsConstructor
public class WebhookController {
    private final PaymentRepository paymentRepository;

    @Value("${STRIPE_WEBHOOK_SECRET}")
    private String endpointSecret;

    @PostMapping
    public ResponseEntity<String> handleStripeWebhook(
            @RequestParam("stripe-signature") String sigHeader,
            @RequestBody String payload) {

        try {
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
            log.info("Received Stripe webhook: {}", event.getType());

            if ("payment_intent.succeeded".equals(event.getType())) {
                EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
                PaymentIntent paymentIntent = (PaymentIntent) dataObjectDeserializer.getObject()
                        .orElseThrow(() -> new RuntimeException("Failed to deserialize PaymentIntent"));

                paymentRepository.findByStripePaymentIntentId(paymentIntent.getId()).ifPresent(payment -> {
                    payment.setStatus(Payment.PaymentStatus.SUCCEEDED);
                    payment.setUpdatedAt(LocalDateTime.now());
                    paymentRepository.save(payment);
                    log.info("Payment {} updated to SUCCEEDED", payment.getId());
                });
            }
        } catch (Exception e) {
            log.error("Webhook error: {}", e.getMessage());
            return ResponseEntity.status(400).body("Webhook error");
        }

        return ResponseEntity.ok("Event handled");
    }
}
