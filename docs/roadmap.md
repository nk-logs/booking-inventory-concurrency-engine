# Project Roadmap

This is a staged plan. Each milestone should end with a runnable result, tests, a reviewed diff, and a short record of decisions and failures found. Numeric targets can be set after baseline measurements and should be adjusted only with a documented reason.

## M0 — Runnable starter baseline

- Java 21 Maven multi-module project: plain Java `engine-core` and thin Spring Boot `api`.
- Domain records and a naive check-then-insert booking service.
- PostgreSQL schema sketch and an API endpoint.
- Deterministic concurrent test that demonstrates the baseline race.
- **Exit:** build and tests pass; API starts locally; README documents the known flaw.

## M1 — Durable engine and independent checker

- Move to explicit seat state transitions and persist operations in PostgreSQL.
- Add compare-and-set versioning and a history record for invocation and result.
- Build a separate checker for double confirmation and prove it catches the M0 race.
- **Exit:** seeded concurrent run is reproducible; checker passes on corrected runs and fails on the planted baseline bug.

## M2 — Holds, expiry, and fencing

- Add hold, release, confirm, database-time expiry, and monotonic fencing tokens enforced at storage.
- Exercise sweeper/confirm races and delayed zombie holders with a controllable clock.
- **Exit:** randomized expiry schedules never permit a stale hold to confirm; checker catches a removed token guard.

## M3 — Idempotency and payment simulation

- Store idempotency keys, request fingerprints, and responses atomically with effects.
- Add a payment simulator for timeout, failure, lost response, and duplicate callback cases.
- **Exit:** retries and payment faults produce at most one booking and one successful charge per key.

## M4 — Event log and crash recovery

- Append events transactionally; define deterministic apply and replay; reconcile pending payments after restart.
- Add kill points around checkout boundaries and compare replayed state with live projections.
- **Exit:** crash runs preserve the booking/charge invariants and replay produces the same state hash.

## M5 — Multi-node and fault injection

- Run three API processes against shared PostgreSQL; add seeded load generation, process kills, and a fault proxy.
- Merge node histories and event log in the checker; add deliberate mutation cases.
- **Exit:** measured workload has no invariant violations and each planned mutation is detected.

## M6 — Group allocation and waitlist

- Implement all-or-nothing group holds and adjacent-seat search with a consistent lock order.
- Add cancellation/refund and FIFO waitlist cascade behavior.
- **Exit:** overlapping group workloads have no partial groups or deadlocks; cancellation restores inventory once.

## M7 — Admission, performance, and operator view

- Add admission control or a waiting room, fairness measurements, and performance tuning.
- Add a local seat map and admin/report page; publish a reproducible final run report.
- **Exit:** report measured p50/p99, workload parameters, checker results, replay equality, and fairness outcomes.

## Working rules

- Keep work focused on a milestone; commit in small, reviewable changes.
- Run tests and inspect the diff after meaningful changes.
- Record seeds, exact commands, expected behavior, and observed failures.
- Keep secrets and real personal data out of the repository and upload archive.
- Treat this roadmap as an engineering plan, not as submission text.
