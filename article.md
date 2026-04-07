# From JPA to R2DBC: Hexagonal Racing Results with Spring

**Target audience:** You’re comfortable with Spring Boot, know the basics of reactive streams (Mono/Flux), and have used Spring Data JPA. You want to apply the same clean architecture ideas to reactive persistence—without turning it into a “reactive 101” tutorial.

---

## 1. Why another R2DBC article?

Most posts stop at: “here’s a reactive repository for `User`.” Useful, but not enough when you need **real business logic**, **complex queries**, and a structure that scales.

This one is different: we use a **concrete domain** (race results: riders, motos, grid vs finish positions), implement it with **hexagonal architecture and DDD**, and push Spring Data R2DBC into **non-trivial queries**—aggregations, custom SQL, projections—while keeping the domain free of infrastructure.

You’ll see how to:

- Define **repository ports** in the domain and implement them with R2DBC.
- Use **simple derived queries** and **custom SQL** for things like “who are the top 10 riders overall, ranked by sum of finish positions across all events?”
- Introduce **read models / projections** for reporting (e.g. rider consistency over several races) without polluting your aggregates.

No “what is reactive” deep dive—we assume you’ve seen `Mono` and `Flux` before. Focus is on **where** R2DBC lives in the architecture and **how** to express real requirements in it.

---

## 2. The domain: a BMX event, not just a User

To make repositories and queries meaningful, we need a domain that justifies them.

**Core concepts:**

- **Event** — e.g. “BMX European Cup Round 1”.
- **Rider** — name, number, team.
- **Moto** — one race within an event (Moto 1, 2, 3, semi, final), for a given rider category.
- **EventEntry** — one rider’s participation in one moto: links rider + event + **moto name** (e.g. Moto 1, Semi, Final) + **grid position** and **finish position**. This is our main aggregate.

**Business questions we’ll implement:**

1. **Top winners** — “Who are the 10 best riders across all events?” Rank by **sum of finish positions**: e.g. a rider with 1st+1st+2nd has sum 4; another with 1st+2nd+2nd has sum 5; another with 2nd+2nd has sum 4. Lower sum = better. We order by this sum and take the top 10.
2. **Consistency** — “Who’s most consistent over the last N races?”  
   Needs: aggregates over multiple races (e.g. average finish, min races count).
3. (You can extend) — “Which manufacturers qualify well but drop in the motos or final?”  
   Needs: joins rider/moto and grid vs finish stats.

This gives us a reason to go beyond `findAll()` and use custom queries and projections.

---

## 3. Hexagonal + DDD in one picture

R2DBC is an **adapter** to the database. The domain and application layers don’t depend on it.

**Layers:**

- **Domain** — Aggregates, value objects, **repository ports** (interfaces). No Spring, no SQL.
- **Application** — Use cases / services that orchestrate domain and call ports. They speak in domain terms (e.g. `EventId`, `findTopWinners`).
- **Infrastructure** — R2DBC entities, Spring Data R2DBC repositories, SQL, mappers. These implement the ports and translate to/from the persistence model.

Flow: **HTTP/API → Application Service → Domain (ports) → R2DBC Adapter → PostgreSQL.**

So: “simple repository” and “custom queries” are **adapter concerns**; the domain only sees method names and types that match the ubiquitous language.

---

## 4. Domain model and ports (DDD)

We keep the domain independent of Spring and R2DBC. Repository is an **interface** here.

**Identifiers and value objects:**

```java
public record EventId(UUID value) {}
public record RiderId(UUID value) {}
public record EventEntryId(UUID value) {}
```

**Aggregate (simplified):**

```java
public final class EventEntry {
    private final EventEntryId id;
    private final EventId eventId;
    private final RiderId riderId;
    private final String motoName;
    private final int gridPosition;
    private final int finishPosition;

    public EventEntry(EventEntryId id, EventId eventId, RiderId riderId,
                      String motoName, int gridPosition, int finishPosition) {
        this.id = id;
        this.eventId = eventId;
        this.riderId = riderId;
        this.motoName = motoName;
        this.gridPosition = gridPosition;
        this.finishPosition = finishPosition;
    }

    /** Domain logic: positions gained from gate to finish */
    public int positionsGained() {
        return gridPosition - finishPosition;
    }

    // getters...
}
```

**Repository port (domain):**

```java
public interface EventEntryRepository {
    Flux<EventEntry> findByEvent(EventId eventId);
    Mono<EventEntry> save(EventEntry entry);

    /** Top N riders across events, ranked by sum of finish positions (lower = better) */
    Flux<TopWinnerStanding> findTopWinners(int limit);
}
```

We need a small read-model type for the result (domain or application layer):

```java
/** Standings entry: rider + sum of finish positions across events */
public record TopWinnerStanding(RiderId riderId, long sumOfPositions, int racesCount) {}
```

Takeaway: the port uses **domain types** and **domain wording** (“top winners”, “sum of positions”). Whether the implementation uses `SUM(finish_position)` and `GROUP BY rider_id` is an adapter detail. Whether the implementation uses derived queries or raw SQL is an adapter detail.

---

## 5. Spring R2DBC adapter: simple repository

Infrastructure side: we need a persistence model and a Spring Data R2DBC repository, then an adapter that implements the port and maps to the domain.

**R2DBC entity (infrastructure):**

```java
@Table("event_entries")
public class EventEntryEntity {

    @Id
    private UUID id;

    @Column("event_id")
    private UUID eventId;

    @Column("rider_id")
    private UUID riderId;

    @Column("moto_name")
    private String motoName;

    @Column("grid_position")
    private int gridPosition;

    @Column("finish_position")
    private int finishPosition;

    // getters/setters...
}
```

**Spring Data R2DBC repository:**

```java
public interface SpringDataEventEntryRepository
        extends ReactiveCrudRepository<EventEntryEntity, UUID> {

    Flux<EventEntryEntity> findByEventId(UUID eventId);
}
```

**Adapter implementing the port:**

```java
@Component
public class R2dbcEventEntryRepository implements EventEntryRepository {

    private final SpringDataEventEntryRepository delegate;

    public R2dbcEventEntryRepository(SpringDataEventEntryRepository delegate) {
        this.delegate = delegate;
    }

    @Override
    public Flux<EventEntry> findByEvent(EventId eventId) {
        return delegate.findByEventId(eventId.value())
                       .map(this::toDomain);
    }

    @Override
    public Mono<EventEntry> save(EventEntry entry) {
        return delegate.save(toEntity(entry))
                       .map(this::toDomain);
    }

    private EventEntry toDomain(EventEntryEntity e) {
        return new EventEntry(
            new EventEntryId(e.getId()),
            new EventId(e.getEventId()),
            new RiderId(e.getRiderId()),
            e.getMotoName(),
            e.getGridPosition(),
            e.getFinishPosition()
        );
    }

    private EventEntryEntity toEntity(EventEntry d) {
        var e = new EventEntryEntity();
        e.setId(d.id().value());
        e.setEventId(d.eventId().value());
        e.setRiderId(d.riderId().value());
        e.setMotoName(d.motoName());
        e.setGridPosition(d.gridPosition());
        e.setFinishPosition(d.finishPosition());
        return e;
    }
}
```

We’ll add `findTopWinners` (overall standings) in the next section. Important: **mapping stays in the adapter**; the domain never sees `EventEntryEntity` or column names.

---

## 6. Custom queries: complex race statistics

Here’s where R2DBC pays off: we express business questions in SQL and still hide them behind the same port.

**Top winners across all events (by sum of positions)**

We want the **10 best riders overall**: rank by the **sum of their finish positions** in every race. Example: a rider with 1st, 1st, 2nd has sum 1+1+2 = 4; one with 1st, 2nd, 2nd has 5; one with 2nd, 2nd has 4. Lower sum = better, so we `ORDER BY sum_of_positions ASC` and `LIMIT 10`. Spring Data R2DBC supports this with a custom `@Query` and a projection:

```java
/** Projection for R2DBC result (alias for column mapping) */
public record TopWinnerRow(UUID riderId, Long sumOfPositions, Integer racesCount) {}
```

Add this method to the same `SpringDataEventEntryRepository` (Spring Data allows different return types per method):

```java
    @Query("""
           SELECT rider_id AS "riderId",
                  SUM(finish_position) AS "sumOfPositions",
                  COUNT(*) AS "racesCount"
           FROM event_entries
           GROUP BY rider_id
           ORDER BY "sumOfPositions" ASC
           LIMIT :limit
           """)
    Flux<TopWinnerRow> findTopWinnersBySumOfPositions(int limit);
```

> [!IMPORTANT]
> **PostgreSQL Alias Case-Sensitivity and Naming**: By default, PostgreSQL folds unquoted identifiers to lowercase. Spring Data R2DBC can often map `snake_case` database names (like `rider_id`) to `camelCase` Java fields (like `riderId`). However, when using **manual `@Query` projections with Java Records**, Spring Data expects a strictly matching name. By using quoted aliases like `AS "sumOfPositions"`, we ensure the case remains intact so the record mapper can do its job perfectly, avoiding any `null` result fields.

In the adapter that implements `EventEntryRepository`, map the row to the domain standing:

```java
@Override
public Flux<TopWinnerStanding> findTopWinners(int limit) {
    return delegate.findTopWinnersBySumOfPositions(limit)
                   .map(row -> new TopWinnerStanding(
                       new RiderId(row.riderId()),
                       row.sumOfPositions(),
                       row.racesCount()));
}
```

Application and domain only see `findTopWinners(int limit)` returning `Flux<TopWinnerStanding>`; they don’t care that we used `SUM(finish_position)` and `GROUP BY rider_id`.

**Consistency over several races (projection / read model)**

For “most consistent riders over last N events” we don’t necessarily need full aggregates—a **projection** (read model) is enough. We can keep it in the adapter or a dedicated read-side.

Example projection DTO:

```java
public record RiderConsistencyView(
        UUID riderId,
        double averageFinish,
        int racesCount
) {}
```

Repository (e.g. in infrastructure):

```java
public interface RiderStatsRepository {

    @Query("""
           SELECT rider_id AS "riderId",
                  AVG(finish_position) AS "averageFinish",
                  COUNT(*) AS "racesCount"
           FROM event_entries
           WHERE event_id IN (:eventIds)
           GROUP BY rider_id
           HAVING COUNT(*) >= :minRaces
           ORDER BY "averageFinish" ASC
           """)
    Flux<RiderConsistencyView> findConsistentRiders(List<UUID> eventIds, int minRaces);
}
```

Your application service can then call this for a “last N events” use case (e.g. resolve last N event IDs, then call `findConsistentRiders(eventIds, minRaces)`). The domain port can expose something like `findConsistentRiders(Set<EventId> eventIds, int minRaces)` returning a simple DTO or domain-friendly type—again, implementation stays in the adapter.

Takeaway: **aggregations and reporting** can be handled with custom SQL and projections without pushing SQL or R2DBC into the core domain.

---

## 7. Use case and API (putting it together)

Application service stays thin and uses only ports:

```java
@Service
public class EventStatisticsService {

    private final EventEntryRepository eventEntryRepository;

    public EventStatisticsService(EventEntryRepository eventEntryRepository) {
        this.eventEntryRepository = eventEntryRepository;
    }

    public Flux<TopWinnerStanding> topWinners(int limit) {
        return eventEntryRepository.findTopWinners(limit);
    }
}
```

Controller maps IDs and DTOs. 

**Pro Tip: Naming and Structure**
In REST, we use nouns for resources and **query params for filtering/pagination** (e.g. `limit`). But for **parent-child relationships**, use **nested paths**:
- `GET /standings?limit=10` — (Filter/Option) Top riders across all races.
- `GET /events/{id}/entries` — (Relationship) Results for a specific event.

```java
@RestController
public class StandingsController {

    private final EventStatisticsService service;

    public StandingsController(EventStatisticsService service) {
        this.service = service;
    }

    /** GET /standings?limit=10 — filtering top riders by sum of finish positions */
    @GetMapping("/standings")
    public Flux<TopWinnerStandingDto> getStandings(@RequestParam(defaultValue = "10") int limit) {
        return service.topWinners(limit)
                      .map(TopWinnerStandingDto::fromDomain);
    }
}
```

End-to-end: **HTTP → Controller → Service → Port → R2DBC adapter → DB**, with domain and queries clearly separated.

---

## 8. Takeaways

- **Hexagonal architecture** keeps R2DBC in the infrastructure. The domain defines repository **ports**; the adapter implements them with Spring Data R2DBC and SQL.
- **DDD** gives you a clear language: “top winners”, “by event”, “consistent riders”. Repository method names and parameters reflect that; implementation details don’t leak.
- **Spring Data R2DBC** supports both **derived methods** and **custom `@Query`** for complex logic (ordering by expressions, GROUP BY, HAVING). Use **projections** for read-heavy/reporting use cases so you don’t overload your aggregates.

If you want to go further: add **transactions** with `TransactionalOperator`, **testing** with Testcontainers and R2DBC, or extend the model (e.g. lap times, DNF reasons) and more manufacturer/rider analytics. The same pattern—port in domain, R2DBC in adapter—scales.

---

*You can adapt this structure to your own domain: identify the aggregates and the questions you need to answer, define ports, then implement them with simple and custom R2DBC queries.*
