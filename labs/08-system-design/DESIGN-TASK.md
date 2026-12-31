# Design task: one rate limit across many instances

## Today

The public API is served by one instance. Each request goes through a `RateLimiter`
(`labs/08-system-design`, `FixedWindowLimiter` with `InMemoryCounterStore`): 100 requests per minute per API key.

## The change

Next month the API runs on 4 instances behind a round-robin load balancer, growing to 12 within a year.
With the in-memory store each instance counts on its own, so a key can make 400 (later 1,200) requests a minute.

## Requirements

| # | Requirement |
| --- | --- |
| R1 | The limit (100 per minute per key) holds across all instances. Up to 5% over the limit is acceptable. |
| R2 | The limiter adds at most 5 ms at p99 to a request. |
| R3 | Peak traffic: 2,000 requests per second in total, from about 5,000 active keys. |
| R4 | If the shared counter store is down, the API keeps serving requests. Briefly allowing too many is better than refusing everyone. |
| R5 | The team runs Java 21 services on Kubernetes and already operates PostgreSQL. It has no Redis yet. |

## Not in scope

- Per-endpoint limits, paid tiers, billing.
- Changing the load balancer.

## What to deliver

An ADR in `labs/08-system-design/docs/` that picks a design, says why, and lists what it gives up.
