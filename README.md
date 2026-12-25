<p align="center"><img src="assets/banner.svg" alt="E-Commerce Microservices" width="100%"></p>

# 🛒 E-Commerce Microservices Backend

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-brightgreen)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-event--driven-black)
![Redis](https://img.shields.io/badge/Redis-caching-red)
![MySQL](https://img.shields.io/badge/MySQL-8.4-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

An event-driven e-commerce backend made of six services behind an API gateway, started with a single Docker Compose command.

## 🏗️ Architecture

```mermaid
flowchart LR
    Client --> GW[API Gateway :9000]
    GW --> Auth
    GW --> Product
    GW --> Cart
    GW --> Inventory
    GW --> Order
    Auth -- user-registered --> Kafka[(Kafka)]
    Product -- product-created --> Kafka
    Order -- order-created / order-confirmed --> Kafka
    Inventory -- stock-result --> Kafka
    Kafka --> Inventory
    Kafka --> Order
    Kafka --> Cart
    Kafka --> Notification
    Product --- Redis[(Redis)]
    Cart --- Redis
```

## 🔄 How an order flows

```mermaid
sequenceDiagram
    participant C as Client
    participant O as Order
    participant K as Kafka
    participant I as Inventory
    C->>O: POST /orders (via gateway)
    O-->>C: PENDING
    O->>K: order-created
    K->>I: reserve stock
    I->>K: stock-result
    K->>O: CONFIRMED or CANCELLED
    O->>K: order-confirmed (if successful)
    Note over K: Cart and Notification react
```

## ✨ Highlights

- **Asynchronous order flow:** orders start as `PENDING` and become `CONFIRMED` or `CANCELLED` through Kafka events.
- **No overselling:** stock is reduced with a single conditional database update.
- **Idempotent consumer:** a repeated order message does not reduce stock twice.
- **Security:** BCrypt password hashing and JWT authentication.
- **Caching:** Redis caches product lookups and searches, and stores carts.

## 📊 Measured results

Local test with Apache JMeter: product search over 100,000+ rows, 5,000 requests, 50 threads, same keyword repeated.

| Metric | Without cache | With Redis |
|---|---|---|
| Average response time | 88 ms | **6 ms** |
| Throughput | 523 req/s | **4,105 req/s** |
| Error rate | 0% | 0% |

Gains for varied search terms would usually be smaller.

<details>
<summary>📸 JMeter screenshots</summary>

**Without cache**

![JMeter without cache](assets/jmeter-before.png)

**With Redis**

![JMeter with Redis](assets/jmeter-after.png)

</details>

**Load test:** 10,000 requests to fetch a product by id, 0% errors.

![Load test](assets/load-10000.png)

**Test coverage (JaCoCo):** Inventory 97%, Order 96%. Integration tests use a real MySQL database and a mocked Kafka sender.

**Order service coverage report**

![Order coverage](assets/coverage-order.png)

**Inventory service coverage report**

![Inventory coverage](assets/coverage-inventory.png)

## 🚀 Run it

You need Docker Desktop.

```bash
git clone https://github.com/surajqwert/Ecommerce-Backend.git
cd Ecommerce-Backend/product-service
docker compose up -d --build
```

The API is at `http://localhost:9000`.

## 🔌 API

| Method | Endpoint | Token needed |
|---|---|---|
| POST | `/auth/register`, `/auth/login` | No |
| GET | `/products/{id}`, `/products/search?keyword=` | No |
| POST | `/products` | Yes |
| PUT, DELETE | `/products/{id}` | Yes |
| GET | `/inventory/{id}` | Yes |
| PUT | `/inventory/{id}?quantity=` | Yes |
| GET | `/cart` | Yes |
| PUT | `/cart/{productId}?quantity=` | Yes |
| DELETE | `/cart/{productId}` | Yes |
| POST | `/orders` | Yes |
| GET | `/orders/{id}` | Yes |

## 🔭 Next improvements

- Admin role for product and stock changes
- Outbox pattern and dead-letter topics
- Externalised secrets (the ones here are for local demo only)
