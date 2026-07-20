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
            @RequestHeader("Stripe-Signature") String sigHeader,
            @RequestBody String payload) {

        try {
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
            log.info("Received Stripe webhook: {}", event.getType());

            if ("payment_intent.succeeded".equals(event.getType())) {
                PaymentIntent paymentIntent = (PaymentIntent) event.getData().getObject();

                log.info("Processing PaymentIntent ID: {}", paymentIntent.getId());

                paymentRepository.findByStripePaymentIntentId(paymentIntent.getId()).ifPresentOrElse(payment -> {
                    payment.setStatus(Payment.PaymentStatus.SUCCEEDED);
                    payment.setUpdatedAt(LocalDateTime.now());
                    paymentRepository.save(payment);
                    log.info("Payment {} updated to SUCCEEDED", payment.getId());
                }, () -> {
                    log.warn("No pending payment record found in database for Stripe ID: {}", paymentIntent.getId());
                });
            }
        } catch (Exception e) {
            log.error("Webhook error: {}", e.getMessage());
            return ResponseEntity.status(400).body("Webhook error");
        }

        return ResponseEntity.ok("Event handled");
    }
}
