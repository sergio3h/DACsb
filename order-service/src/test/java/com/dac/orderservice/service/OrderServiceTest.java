package com.dac.orderservice.service;

import com.dac.orderservice.dto.OrderCreatedEvent;
import com.dac.orderservice.model.Order;
import com.dac.orderservice.model.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderProducer orderProducer;

    @InjectMocks
    private OrderService orderService;

    @Captor
    private ArgumentCaptor<OrderCreatedEvent> eventCaptor;

    @Test
    void createOrder_savesOrderAndPublishesEvent() {
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderService.OrderRequest request = new OrderService.OrderRequest(
                "cust-123",
                new BigDecimal("42.50"),
                "usd"
        );

        Order createdOrder = orderService.createOrder(request);

        assertThat(createdOrder.getId()).isNotNull();
        assertThat(createdOrder.getCustomerId()).isEqualTo("cust-123");
        assertThat(createdOrder.getTotalAmount()).isEqualByComparingTo("42.50");
        assertThat(createdOrder.getCurrency()).isEqualTo("usd");
        assertThat(createdOrder.getStatus()).isEqualTo(Order.OrderStatus.PENDING);
        assertThat(createdOrder.getCreatedAt()).isNotNull();

        verify(orderRepository).save(any(Order.class));
        verify(orderProducer).sendOrderCreatedEvent(eventCaptor.capture());

        OrderCreatedEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.getOrderId()).isEqualTo(createdOrder.getId());
        assertThat(publishedEvent.getCustomerId()).isEqualTo("cust-123");
        assertThat(publishedEvent.getAmount()).isEqualByComparingTo("42.50");
        assertThat(publishedEvent.getCurrency()).isEqualTo("usd");
        assertThat(publishedEvent.getTimestamp()).isEqualTo(createdOrder.getCreatedAt());
    }

    @Test
    void getOrder_whenOrderExists_returnsOrder() {
        Order order = Order.builder()
                .id("order-123")
                .customerId("cust-123")
                .totalAmount(new BigDecimal("25.00"))
                .currency("usd")
                .status(Order.OrderStatus.PENDING)
                .build();

        when(orderRepository.findById("order-123")).thenReturn(Optional.of(order));

        Order found = orderService.getOrder("order-123");

        assertThat(found).isSameAs(order);
    }

    @Test
    void getOrder_whenOrderDoesNotExist_throwsRuntimeException() {
        when(orderRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> orderService.getOrder("missing"));
    }
}
