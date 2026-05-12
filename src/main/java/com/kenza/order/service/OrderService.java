package com.kenza.order.service;

import com.kenza.order.event.OrderEvents.*;
import com.kenza.order.model.Order;
import com.kenza.order.model.OrderItem;
import com.kenza.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public Order createOrder(String customerEmail, String customerName, String shippingAddress, List<OrderItem> items) {
        BigDecimal total = items.stream()
            .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
            .customerEmail(customerEmail).customerName(customerName)
            .shippingAddress(shippingAddress).totalAmount(total)
            .build();

        Order saved = orderRepository.save(order);
        items.forEach(i -> i.setOrder(saved));
        saved.setItems(items);
        orderRepository.save(saved);

        // Publish event — triggers inventory + payment + email listeners
        eventPublisher.publishEvent(new OrderCreatedEvent(this, saved));
        return saved;
    }

    public Order shipOrder(Long id, String trackingNumber) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found: " + id));
        order.setStatus(Order.OrderStatus.SHIPPED);
        Order saved = orderRepository.save(order);
        eventPublisher.publishEvent(new OrderShippedEvent(this, saved, trackingNumber));
        return saved;
    }

    public List<Order> getAll() { return orderRepository.findAll(); }
    public Order getById(Long id) { return orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found: " + id)); }
    public List<Order> getByEmail(String email) { return orderRepository.findByCustomerEmail(email); }
}
