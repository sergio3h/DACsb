package com.dac.orderservice.service;

import com.dac.orderservice.dto.OrderCreatedEvent;
import com.dac.orderservice.model.Order;
import com.dac.orderservice.model.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;

    @Transactional
    public Order createOrder(OrderRequest request) {
        Order order = Order.builder()
                .id(UUID.randomUUID().toString())
                .customerId(request.customerId())
                .totalAmount(request.totalAmount())
                .currency(request.currency())
                .status(Order.OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(savedOrder.getId())
                .customerId(savedOrder.getCustomerId())
                .amount(savedOrder.getTotalAmount())
                .currency(savedOrder.getCurrency())
                .timestamp(savedOrder.getCreatedAt())
                .build();

        orderProducer.sendOrderCreatedEvent(event);

        return savedOrder;
    }

    public Order getOrder(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public record OrderRequest(String customerId, java.math.BigDecimal totalAmount, String currency) {}
}
