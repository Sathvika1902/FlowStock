# FlowStock — Real-Time Inventory Sync Service

An event-driven e-commerce backend. Placing an order asynchronously drives inventory
changes across independent Spring Boot microservices communicating over **Apache Kafka**,
with **Redis** caching, **PostgreSQL** persistence, all wired together with **Docker Compose**.

## Architecture

```
Client ──POST /orders──► Order Service ──OrderPlaced──►┌ order-events ┐
                              ▲                         │             │
                              │                         ▼             ▼
                    InventoryUpdated            Inventory Service   Notification Service
                              │                 (Redis cache +      (logs alerts for
                        ┌ inventory-events ┐     stock decrement)    every event)
                        └─────────◄─────────┘
```

| Service | Port | Responsibility |
|---|---|---|
| **order-service** | 8081 | REST API to place orders; produces `OrderPlaced`; consumes `InventoryUpdated` to set order `CONFIRMED`/`REJECTED` |
| **inventory-service** | 8082 | Consumes `OrderPlaced`; decrements stock; Redis cache w/ write-through invalidation; idempotent; produces `InventoryUpdated`; retry + DLQ |
| **notification-service** | 8083 | Consumes both topics; simulates email/SMS alerts (logs) |

Infra: Kafka + Zookeeper, Redis, PostgreSQL (`orderdb`, `inventorydb`).

## Feature coverage

- **Kafka event streaming** — two topics, JSON payloads with type mappings.
- **Redis cache + invalidation** — `getStock` is `@Cacheable`; every stock write does a write-through `cache.put`.
- **Duplicate events** — `processed_events` table makes consumption idempotent.
- **Insufficient stock** — publishes `INSUFFICIENT_STOCK` → order `REJECTED`.
- **Retry + Dead Letter Queue** (stretch) — `DefaultErrorHandler` retries twice then routes to `order-events.DLT`.
- **Optimistic locking** — `@Version` on inventory rows guards concurrent decrements.

## Prerequisites

- Docker + Docker Compose (that's all — Java/Maven only needed for local, non-Docker runs).

## Run everything

```bash
cd flowstock
docker compose up --build          # first build pulls images + compiles all 3 services (~a few min)
```

Wait until `order-service`, `inventory-service`, `notification-service` log "Started ...Application".

## Try it

```bash
./demo.sh          # scripted end-to-end walk-through
```

…or manually:

```bash
# seed stock
curl -X POST localhost:8082/inventory -H 'Content-Type: application/json' \
  -d '{"productId":"WIDGET-1","stock":10}'

# place an order (returns 202 with a PENDING order + id)
curl -X POST localhost:8081/orders -H 'Content-Type: application/json' \
  -d '{"productId":"WIDGET-1","quantity":3}'

# check the order status (becomes CONFIRMED within ~1s)
curl localhost:8081/orders/<order-id>

# check remaining stock (served via Redis)
curl localhost:8082/inventory/WIDGET-1
```

Watch the async choreography live:

```bash
docker compose logs -f notification-service
```

## Verify the interesting bits

**Insufficient stock → REJECTED**
```bash
curl -X POST localhost:8081/orders -H 'Content-Type: application/json' \
  -d '{"productId":"WIDGET-1","quantity":9999}'
# order ends up REJECTED with a reason
```

**Redis is really caching**
```bash
docker exec -it flowstock-redis redis-cli KEYS 'inventory*'
docker exec -it flowstock-redis redis-cli GET 'inventory::WIDGET-1'
```

**Dead Letter Queue** — a malformed message on `order-events` is retried twice then lands on `order-events.DLT`:
```bash
docker exec -it flowstock-kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 --topic order-events.DLT --from-beginning
```

## Run one service locally (outside Docker)

Keep infra in Docker, run a service from your IDE/Maven against `localhost`:
```bash
docker compose up kafka zookeeper redis postgres
cd order-service && ./mvnw spring-boot:run     # or: mvn spring-boot:run
```
(The `application.yml` defaults already point at `localhost` for Kafka/Postgres/Redis.)

## Stop / reset

```bash
docker compose down          # stop
docker compose down -v       # stop + wipe Postgres volume
```

## Resume-ready summary

> Built **FlowStock**, an event-driven order/inventory system: 3 Spring Boot microservices
> communicating over Apache Kafka, with Redis write-through caching for sub-ms inventory
> reads, PostgreSQL persistence, idempotent consumers for exactly-once effects under
> at-least-once delivery, and a retry/dead-letter-queue strategy — fully containerized with
> Docker Compose.
