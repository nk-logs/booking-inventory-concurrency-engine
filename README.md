# Booking & Inventory Concurrency Engine

An evolving Java 21 project for exploring reliable allocation of scarce seats and slots under concurrent requests and failures.

## Baseline

This repository starts with a deliberately naive check-then-insert booking path. It is a teaching baseline, not safe for real bookings: concurrent requests can both receive success for the same seat. The in-memory API is present to make the behavior runnable; `api/src/main/resources/schema.sql` is the initial PostgreSQL schema sketch.

## Requirements

- Java 21
- Maven 3.9+

## Build and run

```bash
mvn install
mvn -pl api spring-boot:run
```

The API listens on `http://localhost:8080`. Submit a booking with:

```bash
curl -X POST http://localhost:8080/api/bookings \
  -H 'Content-Type: application/json' \
  -d '{"seatId":"11111111-1111-1111-1111-111111111111","buyerId":"buyer-1"}'
```

The test suite forces two callers to pass the availability check before either inserts, demonstrating the race. The next milestones replace this baseline with durable state and independent history checking.

## Planned work

See [docs/roadmap.md](docs/roadmap.md) for the staged project plan and [docs/architecture-notes.md](docs/architecture-notes.md) for the initial boundaries and known baseline limitations.
