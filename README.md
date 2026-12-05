# E-Commerce Microservices

A backend e-commerce system built with **Java 21, Spring Boot 3, Spring Cloud, PostgreSQL and RabbitMQ**.
It goes beyond a basic CRUD course project: service discovery, an API gateway, synchronous calls with
circuit breakers, asynchronous events with a dead-letter queue, atomic stock handling and compensation.

## Architecture

```
                         ┌───────────────────┐
   client ──8080──────►  │    api-gateway    │  Spring Cloud Gateway (routes by path, load-balanced via Eureka)
                         └─────────┬─────────┘
          ┌───────────────┬────────┴────────┬──────────────────┐
          ▼               ▼                 ▼                  ▼
   ┌────────────┐  ┌──────────────┐  ┌──────────────┐  ┌───────────────────┐
   │user-service│  │product-service│ │ order-service│  │notification-service│
   │   :8081    │  │    :8082     │◄─┤    :8083     │  │      :8084        │
   └─────┬──────┘  └──────┬───────┘  └──┬────────┬──┘  └─────────▲─────────┘
         │ userdb          │ productdb   │ orderdb│ publishes       │ consumes
         ▼                 ▼             ▼        ▼                 │
                      PostgreSQL (one database per service)   ┌─────┴──────┐
                                                              │  RabbitMQ  │ order.exchange → queue (+ DLQ)
   discovery-server (Eureka, :8761) – every service registers  └────────────┘
```

| Service | Port | Responsibility |
|---|---|---|
| discovery-server | 8761 | Eureka service registry |
| api-gateway | 8080 | Single entry point, path-based routing |
| user-service | 8081 | Users and addresses (`userdb`) |
| product-service | 8082 | Catalogue, search, atomic stock reserve/release (`productdb`) |
| order-service | 8083 | Cart, orders, calls user/product services, publishes events (`orderdb`) |
| notification-service | 8084 | Consumes order events, stores notifications (`notificationdb`) |



## API summary (via gateway)

| Method | Path | Notes |
|---|---|---|
| GET/POST | `/api/users` | list / create |
| GET/PUT/DELETE | `/api/users/{id}` | |
| GET/POST | `/api/products` | list / create |
| GET | `/api/products/search?keyword=` | name + description, case-insensitive |
| GET/PUT/DELETE | `/api/products/{id}` | DELETE is a soft delete |
| POST | `/api/cart` | header `X-User-ID`; body `{productId, quantity}` |
| GET/DELETE | `/api/cart`, `/api/cart/items/{productId}` | header `X-User-ID` |
| POST | `/api/orders` | place order from cart |
| GET | `/api/orders`, `/api/orders/{id}` | caller's own orders |
| PUT | `/api/orders/{id}/cancel` | releases stock |
| GET | `/api/notifications`, `/api/notifications/user/{id}` | created by the RabbitMQ consumer |

Errors use RFC 7807 `ProblemDetail` JSON (`404` not found, `409` conflict / out of stock,
`400` validation, `503` dependency down).

## Design decisions 

1. **Database per service.** Each service owns its schema; no cross-service joins. order-service stores a
   snapshot of product name and price on each order line, because the catalogue price may change later.
2. **Atomic stock reservation.** `UPDATE products SET stock = stock - :qty WHERE id = :id AND stock >= :qty`
   cannot oversell under concurrent orders and needs no explicit locking. A repository test proves it.
3. **Compensation instead of distributed transactions.** If reserving stock for line 3 fails, order-service
   releases lines 1-2 again (`OrderService.releaseReserved`). This is a simple orchestrated saga.
4. **Circuit breaker + timeouts** on every Feign call (Resilience4j, `ResilienceConfig`).
   404/409 responses are business answers and do not trip the breaker; timeouts and 5xx do.
   Failures surface as a clean `503` through fallback factories.
5. **Async events with RabbitMQ.** The order is saved first; the event is published only **after the DB commit**
   (`@TransactionalEventListener(AFTER_COMMIT)`), so consumers never see rolled-back orders.
6. **Reliable consumer.** Durable queue, 3 retries with exponential backoff, then a dead-letter queue
   (`notification.order-created.dlq`). Handling is **idempotent** (unique `order_id` plus an existence check),
   so duplicate deliveries are harmless.
7. **Independent message contracts.** notification-service has its own copy of the event record and ignores
   unknown fields, so the two services can evolve and deploy separately.

## Known limitations (good "what would you improve" answers)

- **No authentication.** The caller is identified by an `X-User-ID` header. Next step: Spring Security + JWT
  validated at the gateway, with the user id taken from the token.
- **Internal endpoints are exposed.** `/api/products/{id}/reserve|release` are reachable through the gateway.
  Block them at the gateway or move them behind an internal-only route.
- **Event publishing is best-effort.** If RabbitMQ is down right after the commit, the event is lost
  (only logged). The fix is the **transactional outbox pattern**.
- **Remote calls inside a DB transaction** keep a connection open while waiting on other services.
- **`ddl-auto: update`** is used for convenience; use Flyway or Liquibase migrations for real deployments.
- **No payment step**, shipping or inventory history. Orders go straight to `CONFIRMED`.

## Extension ideas

Flyway migrations, JWT + roles, outbox pattern, a `payment-service` (saga step with `PAYMENT_FAILED`
compensation), Redis caching for product reads, distributed tracing (Micrometer Tracing + Zipkin),
Prometheus/Grafana, Kubernetes manifests, contract tests.
