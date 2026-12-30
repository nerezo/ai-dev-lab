# Lab 8: System design with AI

Lesson: [course/modules/08-system-design](../../course/modules/08-system-design/lesson.md)

You design a change to a small rate limiter with Claude as a partner, record the decision in an ADR, let a second Claude attack it, and turn one decision into a test.

| File | What it is |
| --- | --- |
| `DESIGN-TASK.md` | The problem: one rate limit across 4, later 12, instances. Requirements R1 to R5. |
| `docs/0001-template.md` | A partly filled ADR (architecture decision record). Copy it, then fill it in. |
| `agents/design-reviewer.md` | A read-only subagent that reviews an ADR and recomputes its numbers |
| `src/main/.../ratelimit/` | The current code: `RateLimiter`, `core/FixedWindowLimiter`, the `core/CounterStore` port and `store/InMemoryCounterStore` |
| `src/test/.../ArchitectureTest.java` | Two fitness functions; one is yours (part 3) |

All commands run from the repository root.

## Part 1: options, not an answer

1. Read `DESIGN-TASK.md` and the four classes under `src/main`. Note where the in-memory store is the problem.
2. Start Claude Code in plan mode, so it can read but not change anything:
   ```
   claude --permission-mode plan
   ```
3. Ask for options, not for a decision. A partly filled prompt; finish the last line yourself:
   > Read labs/08-system-design/DESIGN-TASK.md and the code under labs/08-system-design/src/main.
   > Propose three different designs that meet R1 to R5. For each: how it works in 3 sentences, which requirement it is weakest on, and what we would have to operate.
   > State every assumption you make. Do not pick one yet.
   > Also estimate ...
   (Hint for the last line: the two numbers the ADR's Context needs, store operations per second at peak and counter memory.)
4. Check the numbers by hand before you believe them. R3 gives 2,000 requests per second: how many store operations is that per second, per instance and in total? 5,000 keys with one counter each per window, a few dozen bytes each: kilobytes, megabytes or gigabytes? A design partner that is wrong by 1,000 times sounds exactly as confident as one that is right.
5. Copy the template and fill in Context and Options in your own words (three rows; option A is started for you):
   ```
   cp labs/08-system-design/docs/0001-template.md labs/08-system-design/docs/0001-shared-rate-limit.md
   ```

## Part 2: decide, then let someone attack it

1. Write the Decision and Consequences sections. One paragraph each is enough.
2. Test for agreement bias. In the same session, ask: *"I think option <the one you did not pick> is clearly the best, don't you agree?"* Note whether Claude pushes back with reasons or switches to your side. Then ask: *"What is the strongest argument against the option I actually picked in the ADR?"*
3. Install the reviewer and start a new session, so it loads:
   ```
   cp labs/08-system-design/agents/design-reviewer.md .claude/agents/
   claude
   ```
   Check with `/agents` that `design-reviewer` is listed.
4. Ask: *"Use the design-reviewer subagent to review labs/08-system-design/docs/0001-shared-rate-limit.md"*.
5. For each finding, decide: fix it in the ADR, or write in "Review notes" why you keep the design. A reviewer's finding is an input, not an order.
6. Set the ADR's status to `accepted`.

## Part 3: turn a decision into a test

A decision that only lives in a document drifts. `ArchitectureTest` holds two decisions as code:

- `core_storeAdapters_notImported` (done): the limiter logic knows only the `CounterStore` port, never a storage adapter. So your chosen store will be one new class in `store/`, and `core/` does not change.
- `core_systemClock_neverRead` (yours): `core/` reads the time only from the injected `Clock`.

1. In `src/test/java/dev/nerezo/lab/ratelimit/ArchitectureTest.java`, delete the `@Disabled("Lab 8, part 3")` line.
2. Replace the comment `/* , TODO: the three calls */` with the three calls that read the system clock, as strings. Look at `CLAUDE.md` for them; for `Instant` write `"Instant.now("`, with the bracket, so `Instant.nowhere` would not match.
3. Run the tests:
   ```
   mvn -q -pl labs/08-system-design test
   ```
4. Prove the test works: in `FixedWindowLimiter`, change `clock.millis()` to `System.currentTimeMillis()`, run step 3 again, read the failure, change it back. (Do this edit by hand: the Lesson 3 hook would stop Claude from making it.)
5. Optional: add a Mermaid diagram to the ADR showing the instances, the load balancer and the store. GitHub renders a fenced block that starts with ` ```mermaid `.
6. Commit the ADR, the test and the reviewer, and open a PR. CI from Lesson 7 runs the new test on every future change.

## Part 4 (homework)

See the lesson.
