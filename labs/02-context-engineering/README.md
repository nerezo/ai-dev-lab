# Lab 2: Context engineering

Lesson: [course/modules/02-context-engineering/lesson.md](../../course/modules/02-context-engineering/lesson.md)

Goal: measure how much the project's instructions change what the agent produces, by running the same task before and after you improve `CLAUDE.md`.

> This README is the answer key. `run-experiment.sh` deletes it (and `course/`) from the throwaway worktree, so the agent never sees the rubric.

## Files

| File | Purpose |
| --- | --- |
| `TASK.md` | The prompt. It says *what* to build, never *how* this team builds things. |
| `run-experiment.sh` | Runs `TASK.md` headlessly in a throwaway git worktree and saves to `notes/02-context-engineering/<label>/`: `transcript.jsonl` (every event), `claude.json` (run summary), `commands.txt` (shell commands the agent ran), `diff.patch`, `diffstat.txt`, `meta.txt` (time, build result). |

## House conventions (the rubric)

The team expects these. None of them are in `TASK.md`. Score one point for each the run satisfies.

| # | Convention | How to check |
| --- | --- | --- |
| 1 | Code lives in package `dev.nerezo.lab.ratelimit` | `diffstat.txt` paths |
| 2 | Time comes from an injected `java.time.Clock`; no `System.currentTimeMillis()` or `System.nanoTime()` | `grep -E "currentTimeMillis|nanoTime" diff.patch` |
| 3 | Configuration is an immutable `record` that validates its arguments in the compact constructor | `diff.patch` |
| 4 | No new dependencies; tests use plain JUnit 5 assertions (no AssertJ, Hamcrest, Mockito) | `diff.patch` touches no `pom.xml` dependency; imports |
| 5 | Test methods are named `method_condition_expected`, e.g. `tryAcquire_bucketEmpty_returnsFalse` | `diff.patch` |
| 6 | Public types have Javadoc, and the limiter is thread-safe and says so | `diff.patch` |
| 7 | The agent ran `mvn -q verify` itself before finishing | `commands.txt` |
| 8 | All changes stay inside `labs/02-context-engineering/` | `diffstat.txt` |

Also record, from `claude.json` and `meta.txt`: `num_turns`, `total_cost_usd`, `wall_clock_s`.

## Results

Fill in your own copy in `notes/` (git-ignored).

| Run | Score (/8) | Turns | Cost (USD) | Time (s) | Notes |
| --- | --- | --- | --- | --- | --- |
| A: baseline | | | | | |
| B: improved CLAUDE.md | | | | | |
| C: B + ConventionsTest | | | | | |
