package com.kenza.order.service;

import com.kenza.order.event.OrderEvents.*;
import com.kenza.order.model.Order;
import com.kenza.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor @Slf4j
public class OrderEventListeners {

    private final OrderRepository orderRepository;

    @EventListener
    @Async
    public void onOrderCreated(OrderCreatedEvent event) {
        Order order = event.getOrder();
        log.info("[INVENTORY] Reserving stock for order #{} — {} items", order.getId(), order.getItems().size());
        order.getItems().forEach(item ->
            log.info("[INVENTORY] Reserved {} x {} ", item.getQuantity(), item.getProductName())
        );
        // Simulate inventory check
        order.setStatus(Order.OrderStatus.CONFIRMED);
        orderRepository.save(order);
        log.info("[INVENTORY] Order #{} confirmed — stock reserved", order.getId());
    }

    @EventListener
    @Async
    public void onOrderConfirmed(OrderConfirmedEvent event) {
        Order order = event.getOrder();
        String txId = "TXN-" + System.currentTimeMillis();
        log.info("[PAYMENT] Processing payment for order #{} — amount: €{}", order.getId(), order.getTotalAmount());
        log.info("[PAYMENT] Transaction ID: {}", txId);
        // Simulate payment processing
        order.setStatus(Order.OrderStatus.PAYMENT_PROCESSED);
        orderRepository.save(order);
        log.info("[PAYMENT] Payment successful for order #{}", order.getId());
    }

    @EventListener
    @Async
    public void onPaymentProcessed(PaymentProcessedEvent event) {
        Order order = event.getOrder();
        log.info("[EMAIL] Sending confirmation to {} for order #{}", order.getCustomerEmail(), order.getId());
        log.info("[EMAIL] Subject: Order Confirmation — Your order is being processed!");
        log.info("[EMAIL] Transaction ID: {}", event.getTransactionId());
        // In production: use JavaMailSender to send real emails
    }

    @EventListener
    @Async
    public void onOrderShipped(OrderShippedEvent event) {
        Order order = event.getOrder();
        log.info("[EMAIL] Sending shipping notification to {}", order.getCustomerEmail());
        log.info("[EMAIL] Tracking number: {}", event.getTrackingNumber());
        log.info("[SHIPPING] Order #{} dispatched with tracking: {}", order.getId(), event.getTrackingNumber());
    }
}
