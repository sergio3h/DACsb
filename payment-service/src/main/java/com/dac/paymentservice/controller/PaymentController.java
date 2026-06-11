package com.dac.paymentservice.controller;

import com.dac.paymentservice.model.Payment;
import com.dac.paymentservice.model.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentRepository paymentRepository;

    @GetMapping("/status/{paymentId}")
    public ResponseEntity<Payment> getPaymentStatus(@PathVariable String paymentId) {
        return paymentRepository.findById(paymentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/history/{customerId}")
    public ResponseEntity<List<Payment>> getPaymentHistory(@PathVariable String customerId) {
        return ResponseEntity.ok(paymentRepository.findByCustomerId(customerId));
    }
}
