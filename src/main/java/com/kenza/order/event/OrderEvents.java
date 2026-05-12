package com.kenza.order.event;

import com.kenza.order.model.Order;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

public class OrderEvents {

    @Getter
    public static class OrderCreatedEvent extends ApplicationEvent {
        private final Order order;
        public OrderCreatedEvent(Object source, Order order) { super(source); this.order = order; }
    }

    @Getter
    public static class OrderConfirmedEvent extends ApplicationEvent {
        private final Order order;
        public OrderConfirmedEvent(Object source, Order order) { super(source); this.order = order; }
    }

    @Getter
    public static class PaymentProcessedEvent extends ApplicationEvent {
        private final Order order;
        private final String transactionId;
        public PaymentProcessedEvent(Object source, Order order, String transactionId) {
            super(source); this.order = order; this.transactionId = transactionId;
        }
    }

    @Getter
    public static class OrderShippedEvent extends ApplicationEvent {
        private final Order order;
        private final String trackingNumber;
        public OrderShippedEvent(Object source, Order order, String trackingNumber) {
            super(source); this.order = order; this.trackingNumber = trackingNumber;
        }
    }
}
