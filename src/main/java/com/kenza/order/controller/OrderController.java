package com.kenza.order.controller;

import com.kenza.order.model.Order;
import com.kenza.order.model.OrderItem;
import com.kenza.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController @RequestMapping("/api/orders") @RequiredArgsConstructor
@Tag(name = "Orders") @CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    @Data
    static class CreateOrderRequest {
        private String customerEmail;
        private String customerName;
        private String shippingAddress;
        private List<ItemRequest> items;

        @Data
        static class ItemRequest {
            private String productName;
            private Integer quantity;
            private BigDecimal unitPrice;
        }
    }

    @PostMapping
    @Operation(summary = "Create order — triggers inventory, payment and email events")
    public ResponseEntity<Order> createOrder(@RequestBody CreateOrderRequest req) {
        List<OrderItem> items = req.getItems().stream()
            .map(i -> OrderItem.builder()
                .productName(i.getProductName()).quantity(i.getQuantity()).unitPrice(i.getUnitPrice()).build())
            .collect(Collectors.toList());
        return ResponseEntity.status(201).body(orderService.createOrder(req.getCustomerEmail(), req.getCustomerName(), req.getShippingAddress(), items));
    }

    @GetMapping public ResponseEntity<List<Order>> getAll() { return ResponseEntity.ok(orderService.getAll()); }
    @GetMapping("/{id}") public ResponseEntity<Order> getById(@PathVariable Long id) { return ResponseEntity.ok(orderService.getById(id)); }
    @GetMapping("/customer/{email}") public ResponseEntity<List<Order>> getByEmail(@PathVariable String email) { return ResponseEntity.ok(orderService.getByEmail(email)); }

    @PostMapping("/{id}/ship")
    @Operation(summary = "Ship order — triggers shipping email event")
    public ResponseEntity<Order> ship(@PathVariable Long id, @RequestParam String trackingNumber) {
        return ResponseEntity.ok(orderService.shipOrder(id, trackingNumber));
    }

    @GetMapping("/health") public ResponseEntity<String> health() { return ResponseEntity.ok("Event Order System running"); }
}
