# Initial Architecture Notes

## Module boundaries

- `engine-core` is plain Java and owns domain types and the first booking behavior. It should not depend on Spring or database APIs.
- `api` is a thin HTTP boundary. It validates requests, calls the engine, and maps outcomes to HTTP responses.
- PostgreSQL is the intended durable store. The baseline schema is a sketch and is not wired to the running API yet.

## Baseline behavior and limitations

The baseline service performs `containsKey(seatId)` followed by `put(seatId, booking)` as separate operations. A concurrency test uses latches to force two callers through the check before either insert. Both receive a successful response, while the map retains only the last booking. This intentionally models the check-then-act race.

The HTTP service is in-memory and loses state on restart. It does not implement holds, idempotency, payment, recovery, or safe concurrency. Do not use it for real inventory.

## Near-term design questions

1. Which operation is the allocation linearization point in the PostgreSQL-backed version?
2. Which history fields are recorded at invocation and at return, and how will the checker treat overlapping operations?
3. Which transaction boundary covers state changes and the event append?
4. How will database time and fencing tokens be enforced across multiple API nodes?
5. How will a planted bug be isolated so the checker is tested independently from the implementation?
