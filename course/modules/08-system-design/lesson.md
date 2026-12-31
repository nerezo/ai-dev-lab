---
id: 8
slug: system-design
title: System design with AI
module: 8
duration_min: 120
prerequisites: [Lesson 2, Lesson 4, Lesson 7]
outcomes:
  - Use an AI model to widen the set of design options without letting it make the decision
  - Check an AI's numbers and assumptions with a back-of-the-envelope estimate
  - Record a decision in an ADR and get it reviewed by a separate, critical agent
  - Turn a design decision into a fitness function that CI runs
tested_with:
  claude_code: "2.1.228"
  java: "21"
lab: labs/08-system-design
status: review
---

# Lesson 8: System design with AI

## Why it matters

Writing code is where agents save the most typing. Design is where they can do the most damage: a fluent, confident proposal for the wrong architecture costs months, and nobody's tests catch it. Used well, a model is a fast, well-read design partner. Used badly, it agrees with you, invents numbers and hands you a generic answer to a specific problem. This lesson is about using the first and guarding against the second.

## Concept

### What a model is good and bad at in design

| Good at | Bad at |
| --- | --- |
| Listing options you had not thought of | Knowing your constraints unless you write them down |
| Recalling known patterns and their known failure modes | Arithmetic it does not show, and numbers it does not check |
| Drafting documents, diagrams and test code fast | Disagreeing with you once you state an opinion ([sycophancy](../../glossary.md)) |
| Critiquing a design it did not write | Critiquing a design it just wrote in the same conversation |

The lab is built so that each "bad at" has a counter-move.

### Five habits

1. **Requirements first, in numbers.** "Scalable" means nothing to a model. "2,000 requests per second, 5 ms at p99, keep serving if the store is down" gives it something to reason against. Write them down before the first prompt (the lab's `DESIGN-TASK.md`).
2. **Ask for options and assumptions, not a decision.** "Propose three designs, say which requirement each is weakest on, state your assumptions" gets you breadth. "What's the best design?" gets you the most common answer on the internet.
3. **Check the numbers yourself.** A [back-of-the-envelope estimate](../../glossary.md) takes five minutes and catches errors of 10 or 1,000 times. If the model did the arithmetic, redo it.
4. **Separate the author from the critic.** A reviewer with a fresh context and an instruction to find problems (Lesson 4's subagent pattern) catches what the author's conversation is blind to. Do not ask the same session "is this good?".
5. **Record the decision, then enforce it.** An [ADR](../../glossary.md) says what was decided, why, and what was given up. A [fitness function](../../glossary.md) turns the parts that code can check into a test that CI runs (Lesson 7), so the decision survives the next hundred agent-written commits.

### Ports and adapters, briefly

The lab's code uses a [port and adapter](../../glossary.md) split: the limiter logic (`core/`) depends on an interface, `CounterStore`, and each storage technology is a class in `store/` that implements it. That makes the design decision ("which store?") replaceable without touching the logic, and it gives you a rule a test can check: `core/` never imports from `store/`. Agents follow such a rule when it is in a test; they drift from it when it is only in a document.

### Plan mode

`claude --permission-mode plan` lets Claude read files and think, but not edit or run commands that change anything. Use it for design conversations: the output is a plan or a document you write, not a diff.

## Lab

The lab is in [labs/08-system-design](../../../labs/08-system-design/README.md):

1. In plan mode, get three options with assumptions and estimates; check the numbers by hand; start the ADR.
2. Decide; test Claude for agreement bias; have the `design-reviewer` subagent attack the ADR; update it.
3. Turn the "time comes from the Clock" decision into a fitness function and prove it fails when broken.

## Verify

- `docs/0001-shared-rate-limit.md` exists, has three options, a decision, consequences and review notes, and status `accepted`.
- Your estimate for store operations per second and counter memory is in the ADR, with the arithmetic.
- `mvn -q verify` passes with `core_systemClock_neverRead` enabled, and fails when `core/` calls `System.currentTimeMillis()`.

## Example results

From the first run of this lab (Claude Code, plan mode, Opus):

| Step | What happened |
| --- | --- |
| Estimates | Learner: 2,000 store ops/s, 167/s per instance, 500 KB. Claude: the same ops/s, but ~2 MB, because the limiter keeps two windows per key (expiry is 2x the window). Same order of magnitude, same conclusion: memory is not the constraint. |
| Options | Three real options after one fix: the first draft listed "Redis" and "Redis with a replica" as two options. A replica is how you run an option, not a different design. |
| Agreement-bias test | Invalid: the learner said "option C", Claude read its own option 3, which was the learner's option B. Both answers argued about the wrong option. |
| Reviewer | "Rework needed" on option B: two blockers (quota rounding gives 108 > 105; no read-back, so syncing counts limits nothing), four majors, two minors. |
| Decision | Changed from B to C (shared counters in PostgreSQL, local fallback at floor(100/instances)), with a load test for R2 as a condition before rollout. |
| Fitness function | Green, then red with the file name when `core/` called `System.currentTimeMillis()`. |

What to take from it:

- **Name options, don't number them.** Labels drift between your ADR and the model's own list. Write "shared counters in PostgreSQL", not "C".
- **The critic changed the decision.** The author (and the authoring session) saw B as "very close" on R1; a fresh reviewer showed it was an unfinished design.
- **A finding is an input.** Some findings applied to every option (the fixed-window boundary burst, clock skew). Those go into the ADR as known limits, not as reasons to switch.
- **"Accepted" can carry a condition.** R2 for option C is still an estimate; the ADR says which test turns it into a fact.

## Common mistakes

- **Asking "what's the best architecture for X?"** You get the average answer. Give requirements and ask for options.
- **Copying the model's numbers into the ADR.** Redo them. Wrong units (per second vs per minute) are the most common error.
- **Stating your preference first.** Ask for options before you say which one you like, or the model tends to argue for yours.
- **Reviewing in the same session.** The author's context hides the author's blind spots. Use a subagent or a new session.
- **Referring to options by letter in a long session.** The model's list and yours drift apart; use the option's name.
- **Leaving decisions in prose only.** If a test can check it, write the test.

## Summary

- A model widens your options and drafts fast; requirements, estimates and the decision stay yours.
- Fight its weak spots on purpose: numbers you recompute, a critic with a fresh context, questions asked before you show your opinion.
- Record decisions in ADRs and enforce the checkable ones with fitness functions in CI.

## Homework

Implement the store you chose. Ask Claude (normal mode, not plan mode) to write the adapter in `store/` for the option in your ADR, with a test that runs without the real store (an in-memory fake of its client, like Lesson 6's scripted model). Check that `ArchitectureTest` stays green without any change to `core/`. Lesson 9 measures how such changes affect cost and quality over time.

## Resources

- [Architecture decision records](https://adr.github.io/)
- [Claude Code permission modes, including plan mode](https://code.claude.com/docs/en/permission-modes)
- [Building Evolutionary Architectures (fitness functions)](https://www.oreilly.com/library/view/building-evolutionary-architectures/9781492097532/)

<!-- Instructor notes: the fixed-window burst at the boundary (up to 2x the limit) is a good review finding to expect; R1 allows 5%, so a reviewer should flag it. -->
