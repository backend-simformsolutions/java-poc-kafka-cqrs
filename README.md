# CQRS + Kafka POC (Backend)

A demo-ready proof of concept showing how **CQRS** and **event-driven architecture** with **Kafka**
improve scalability and decoupling in a realistic backend stack:

- API Gateway
- Keycloak (OAuth2/OIDC)
- Spring Security
- PostgreSQL (write DB + read DB)
- Kafka (KRaft mode — no ZooKeeper)

> Backend-only build. There is no frontend; interact with the services via the API Gateway
> (e.g. `curl` / Postman) and observe the event flow in **Kafka UI**.

## What this POC covers

- Separate **command** and **query** microservices
- Kafka-based asynchronous projection from write model to read model
- Outbox pattern (minimal scheduled outbox publisher)
- OAuth2 resource server security with Keycloak-issued JWTs
- API Gateway routing to command/query services

## CQRS explained

CQRS (Command Query Responsibility Segregation) splits write operations from read operations:

- **Command side** handles state changes and business rules.
- **Query side** handles optimized reads from a separate read model.

In this POC:

1. `POST /api/commands/orders` creates an order in the command DB.
2. Command service stores an outbox event.
3. Scheduler publishes outbox events to Kafka topic `orders.events`.
4. Query service consumes Kafka events and updates read model tables.
5. Clients call query endpoints to read projected state.

Because read and write sides are decoupled, each side can scale independently.

## How Kafka is used

- **Topic**: `orders.events`
- **Producer**: command-service outbox publisher
- **Consumer**: query-service projection listener
- **Key**: aggregate/order id (enables partition ordering per aggregate)
- **Delivery model**: at-least-once (consumer should stay idempotent in production)
- **Coordination**: **KRaft** (Kafka's built-in Raft metadata quorum) — no ZooKeeper container

Kafka is the backbone that decouples write-side transactions from read-side materialization.

## Architecture data flow

```mermaid
flowchart LR
  subgraph client [Client]
    CL[curl / Postman]
  end
  subgraph edge [Edge]
    GW[API_Gateway]
    KC[Keycloak]
  end
  subgraph write [Command_side]
    CS[command-service]
    CDB[(PostgreSQL_command)]
  end
  subgraph messaging [Kafka]
    T[orders_events_topic]
  end
  subgraph read [Query_side]
    QS[query-service]
    RDB[(PostgreSQL_query)]
  end
  CL -->|OIDC_token| KC
  CL -->|Bearer_token| GW
  GW -->|route_commands| CS
  GW -->|route_queries| QS
  CS --> CDB
  CS -->|produce_event| T
  T -->|consume_event| QS
  QS --> RDB
```

## Project structure

```text
java-poc-kafka-cqrs/
├── docker-compose.yml
├── README.md
├── infra/keycloak/realm-export.json
├── api-gateway/
├── command-service/
└── query-service/
```

### Required package structure

Each backend service keeps the package layout:

- `config`
- `controller`
- `entity`
- `repository`
- `service`
- `tools`

## Services

### command-service (port 8082)

- `POST /api/commands/orders`
- Persists write entity (`orders`)
- Stores outbox rows (`outbox_events`)
- Scheduled publisher sends event payloads to Kafka

### query-service (port 8083)

- `GET /api/queries/orders`
- `GET /api/queries/orders/{id}`
- `GET /api/queries/events`
- Kafka consumer projects events to:
  - `order_view` (read model)
  - `event_audit` (event feed)

### api-gateway (port 8080)

- Routes:
  - `/api/commands/**` -> `http://localhost:8082`
  - `/api/queries/**` -> `http://localhost:8083`
- Validates JWT and forwards authorized requests

## Run locally

### 1) Start infrastructure

```bash
docker compose up -d
```

Starts:

- Kafka on `localhost:9092` (KRaft mode)
- Kafka UI on `http://localhost:8089`
- Command Postgres on `localhost:5433`
- Query Postgres on `localhost:5434`
- Keycloak on `http://localhost:8081`

### 2) Build backend modules

```bash
mvn -DskipTests compile
```

### 3) Start backend services

In separate terminals:

```bash
mvn -pl command-service spring-boot:run
mvn -pl query-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

### 4) Exercise the flow

Obtain a JWT from Keycloak, then:

```bash
# place an order (command side)
curl -X POST http://localhost:8080/api/commands/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"customerId":"C1","item":"book","quantity":2}'

# read the projected order view (query side)
curl http://localhost:8080/api/queries/orders -H "Authorization: Bearer $TOKEN"

# inspect the event feed
curl http://localhost:8080/api/queries/events -H "Authorization: Bearer $TOKEN"
```

Watch events pass through the topic in **Kafka UI** → `orders.events` → Messages.

## Keycloak configuration

An initial realm file is included:

- `infra/keycloak/realm-export.json`

Realm:

- `cqrs-poc`

If import did not apply automatically, create the realm/client manually with the same values.

## Real-world applications

- E-commerce order and fulfillment timelines
- Banking ledger write model with multiple read projections
- Inventory reservation + availability search
- Customer 360 dashboards built from event streams

## Scalability and decoupling outcomes

- Write and read services can scale independently
- Query model evolves without impacting write transactions
- Kafka allows asynchronous integration and replayable events
- API gateway centralizes edge concerns (routing/auth/CORS)

## Known POC limitations

- Minimal outbox publisher (no CDC/Debezium)
- Simple JSON event schema (no schema registry)
- Basic error handling/retries
- Single-node Kafka (replication factor 1 — no broker fault tolerance)
- No distributed tracing yet

These are intentional to keep the POC focused on the CQRS + Kafka pattern.
