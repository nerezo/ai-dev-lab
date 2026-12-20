Implement a token-bucket rate limiter in the `labs/02-context-engineering` Maven module.

- A bucket has a capacity (maximum tokens) and a refill rate (tokens per second). It starts full.
- `tryAcquire()` takes one token if available and returns true, otherwise false.
- `tryAcquire(int permits)` does the same for several tokens at once.
- Add unit tests that cover refill over time, capacity limits and invalid input.
