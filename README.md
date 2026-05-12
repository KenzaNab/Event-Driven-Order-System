# Event-Driven Order System

Spring Boot order management system using Spring Application Events. Creating an order automatically triggers inventory reservation, payment processing, and email notifications.

> Java 17 · Spring Boot 3.2 · Spring Events · @Async · H2 · Swagger

## Architecture

```
POST /api/orders
        ↓
  OrderService.createOrder()
        ↓ publishEvent(OrderCreatedEvent)
        ├── [INVENTORY]  Reserve stock (async)
        │       ↓ → Order status: CONFIRMED
        ├── [PAYMENT]   Process payment (async)
        │       ↓ → Order status: PAYMENT_PROCESSED
        └── [EMAIL]     Send confirmation (async)

POST /api/orders/{id}/ship
        ↓ publishEvent(OrderShippedEvent)
        └── [EMAIL] Send tracking number
```

## Quick start
```bash
mvn spring-boot:run
```
API: http://localhost:8080 · Swagger: http://localhost:8080/swagger-ui.html · H2 Console: http://localhost:8080/h2-console

## Example
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerEmail": "kenza@test.com",
    "customerName": "Kenza Nabaghi",
    "shippingAddress": "Hamburg, Germany",
    "items": [
      {"productName": "MacBook Pro", "quantity": 1, "unitPrice": 1999.99}
    ]
  }'
```
Watch the logs — you will see all events firing!

## License
MIT — Kenza Nabaghi
