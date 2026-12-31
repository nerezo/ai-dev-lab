# ADR 0001: <short title of the decision>

- Status: proposed      <!-- proposed | accepted | superseded by ADR 000N -->
- Date: <YYYY-MM-DD>

## Context

The API moves from 1 to 4 (later 12) instances. Rate limits are counted per instance today, so the real
limit grows with the number of instances. Requirements R1 to R5 are in `../DESIGN-TASK.md`.

<!-- Add the numbers that drive the decision. Your own back-of-the-envelope estimate, checked by hand:
     how many counter operations per second hit the store at peak? How much memory do the counters need? -->

## Options

| Option | How it works | Meets R1? | R2 (latency) | R4 (store down) | Cost to run |
| --- | --- | --- | --- | --- | --- |
| A. Shared counters in Redis | Each request increments a key in Redis | Yes | ~1 ms on the same network | ... | New system to operate |
| B. ... | | | | | |
| C. ... | | | | | |

## Decision

<!-- One paragraph: which option, and the main reason in terms of R1 to R5. -->

## Consequences

<!-- What gets better, what gets worse, what we now have to operate or monitor.
     Which decision can be checked by a test? (See part 3.) -->

## Review notes

<!-- What the design reviewer found and what you changed because of it. -->
