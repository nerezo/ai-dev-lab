# ADR 0001: Share rate-limit counts across instances in PostgreSQL

- Status: accepted
- Date: 2026-12-31

## Context

The API moves from 1 to 4 (later 12) instances. Rate limits are counted per instance today, so the real
limit grows with the number of instances. Requirements R1 to R5 are in `../DESIGN-TASK.md`.

Back-of-the-envelope numbers (checked by hand):

- Store load with a shared counter: 2,000 requests/s at peak × 1 operation per request = 2,000 operations/s
  in total, about 167/s per instance at 12 instances.
- Counter memory: 5,000 keys × 2 live windows × ~100-200 bytes ≈ 1-2 MB. Memory is not the constraint;
  latency (R2) and what the team can operate (R5) are.

## Options

| Option                                      | How it works                                                                           | Meets R1?                   | R2 (latency)                              | R4 (store down)                   | R5 (no Redis) | Cost to run                                             |
|---------------------------------------------|----------------------------------------------------------------------------------------|-----------------------------|-------------------------------------------|-----------------------------------|---------------|---------------------------------------------------------|
| A. Shared counters in Redis                 | Each request increments a key in Redis                                                 | Yes                         | ~1 ms on the same network                 | Reject the requests (fail-closed) | No            | A new system to run, monitor and be on call for         |
| B. Local counters + periodic reconciliation | Each instance counts in memory and syncs its counts through PostgreSQL every N seconds | Approximately; depends on N | ~0 ms (in memory, no network call)        | Keep counting locally (fail-open) | Yes           | A background sync job and its monitoring                |
| C. Shared counters in PostgreSQL            | Each request runs one atomic upsert (`INSERT ... ON CONFLICT DO UPDATE ... RETURNING`) | Yes                         | ~3-5 ms on the same network (measure p99) | Fall back to local counters       | Yes           | 2,000 writes/s on the shared DB, cleanup of old windows |

## Decision

We choose option C. It counts exactly (R1) and uses only systems the team already runs (R5).
If PostgreSQL is unreachable, each instance limits locally at floor(100 / instances) per minute
(8 at 12 instances).

## Consequences

- PostgreSQL takes about 2,000 upserts/s at peak.
- We need a job that deletes old windows.
- Before rollout, a load test must show that p99 of the upsert stays under 5 ms, including a hot key.
  Until then R2 is an assumption.
- With the local fallback the limit is stricter during a full outage (12 × 8 = 96).

## Review notes

- Rounding the quota up (12 × 9 = 108): no longer applies, C counts centrally and the fallback rounds down.
- No read-back / undefined upsert semantics: no longer applies, each request is one atomic +1.
- Write load understated: fixed, 2,000 writes/s is stated in Consequences.
- Window boundary: known, fixed window allows up to 2x at the boundary, in every option; a follow-up ADR should consider
  a sliding window.
- Clock skew: we assume instance clocks are NTP-synchronised; applies to all options.
- Partial outage: known gap. Cut-off instances count locally on top of the shared count, so R1 can be exceeded (one
  instance cut off: up to 108).
- R2 not measured: open, see the load test in Consequences.