# bmx-race-results

Companion project for the article **"From JPA to R2DBC: Hexagonal Racing Results with Spring"**.

Demonstrates hexagonal architecture + DDD with Spring Data R2DBC and PostgreSQL using a BMX race-results domain.

---

## Architecture

```
HTTP
 └── infrastructure / web        (controllers, DTOs)
      └── application            (services — orchestrate use cases)
           └── domain / port     (repository interfaces — no Spring, no SQL)
                └── infrastructure / persistence  (R2DBC adapters, entities, projections)
                     └── PostgreSQL
```

| Layer | Package | Depends on |
|---|---|---|
| Domain | `domain.model`, `domain.port`, `domain.readmodel` | nothing |
| Application | `application` | domain |
| Infrastructure | `infrastructure.persistence`, `infrastructure.web` | application + domain |

---

## Requirements

- Java 25 (toolchain in `build.gradle`)
- Gradle 8+ (wrapper included)
- PostgreSQL 15+ (or Docker; the quick start uses `postgres:16-alpine`)

---

## Quick start

### 1. Start PostgreSQL

```bash
docker run -d \
  --name bmx-postgres \
  -e POSTGRES_DB=bmxrace \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:16-alpine
```

### 2. Run the app

```bash
./gradlew bootRun
```

Flyway runs automatically on startup and applies `V1_0__init.sql` (schema + seed data).

---

## API endpoints

Base URL defaults to `http://localhost:8080` (Spring Boot).

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/standings?limit=10` | Top N riders by sum of finish positions |
| `GET` | `/standings/consistency?events={uuid}&events={uuid}&minRaces=2` | Most consistent riders over the given events (repeat `events` per id) |
| `GET` | `/events/{eventId}/entries` | All entries for an event |
| `GET` | `/riders/{riderId}/entries` | All entries for a rider |
| `POST` | `/entries` | Record a new race entry |
| `GET` | `/riders` | List all riders |
| `GET` | `/riders/{id}` | Get a single rider |
| `POST` | `/riders` | Create a rider |
| `DELETE` | `/riders/{id}` | Delete a rider |
| `GET` | `/events` | List all events |
| `GET` | `/events/{id}` | Get a single event |
| `POST` | `/events` | Create an event |
| `DELETE` | `/events/{id}` | Delete an event |

### Example requests

```bash
# Top 10 riders overall
curl http://localhost:8080/standings

# Top 3 riders
curl "http://localhost:8080/standings?limit=3"

# Consistency across two seeded events (repeat `events` for each UUID)
curl "http://localhost:8080/standings/consistency?events=00000000-0000-0000-0000-000000000001&events=00000000-0000-0000-0000-000000000002&minRaces=2"

# Record a race entry
curl -X POST http://localhost:8080/entries \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "00000000-0000-0000-0000-000000000001",
    "riderId": "00000000-0000-0000-0001-000000000001",
    "motoName": "Final",
    "gridPosition": 2,
    "finishPosition": 1
  }'
```

---

## Configuration

Edit `src/main/resources/application.yml` (matches the checked-in file; JDBC is only for Flyway):

```yaml
spring:
  r2dbc:
    url: r2dbc:postgresql://localhost:5432/bmxrace?preferSimpleQueryExecution=true
    username: postgres
    password: postgres
  datasource:
    url: jdbc:postgresql://localhost:5432/bmxrace
    username: postgres
    password: postgres
  flyway:
    enabled: true
    url: jdbc:postgresql://localhost:5432/bmxrace
    user: postgres
    password: postgres
```

---

## Key concepts from the article

- **Repository ports** are defined in the domain (`domain.port`) — no Spring, no SQL.
- **R2DBC adapters** in `infrastructure.persistence.adapter` implement those ports and handle all mapping.
- **Custom `@Query`** methods in Spring Data repos express complex SQL (GROUP BY, SUM, AVG, HAVING) without leaking into the domain.
- **Projections** (`TopWinnerRow`, `RiderConsistencyRow`) map raw SQL results; the domain only sees clean read models.
