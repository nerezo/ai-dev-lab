---
id: 11
slug: capstone
title: "Capstone: a small service, built with your own harness"
module: 11
duration_min: 480
prerequisites: [Lesson 2, Lesson 3, Lesson 4, Lesson 7, Lesson 8, Lesson 9]
outcomes:
  - Design a small service with AI help and record the decisions in ADRs
  - Give one module its own harness: instructions, a rule test and a review agent
  - Build the service feature by feature in small, reviewed PRs with green CI
  - Measure the harness with an eval and check it after a change
tested_with:
  claude_code: "2.1.228"
  java: "21"
lab: labs/11-<your-service>
status: draft
---

# Capstone: a small service, built with your own harness

## Why it matters

Each lesson so far trained one tool on a small, prepared exercise. Real work is not split that way: a design decision changes what the instructions must say, a new convention needs a test and a grader rule, a review finds something CI should have caught. The capstone puts everything together on one small but real service, from the first requirement to a measured harness. What you build is yours: a working service, its design records, and the harness that produced it.

## The service

Pick one small HTTP service. The example in this lesson is a **link shortener**: `POST /links` with a long URL returns a short code, `GET /{code}` redirects, `GET /links/{code}/stats` returns the click count. Other good choices: a task tracker API, or a generic version of a service from your own work (leave out anything confidential: this repository is published).

Constraints, so the harness stays the point:

- Java 21, standard library only. The JDK's `com.sun.net.httpserver.HttpServer` is enough for HTTP; storage starts in memory behind a port, like Lesson 8.
- Small: four to six endpoints. Scope grows only through an ADR.

## The four phases

Do them in order. Each phase ends with a PR, reviewed and merged with CI green.

### Phase 1: design (Lesson 8)

1. Create the module with your own skill from Lesson 4: `/new-lab 11-<your-service>`.
2. Write `labs/11-<your-service>/docs/REQUIREMENTS.md`: what the service does, and numbered requirements with numbers in them (traffic, latency, size, what happens when a part fails).
3. In plan mode, ask for three designs with assumptions and estimates, by name. Check the numbers by hand.
4. Write `docs/0001-<decision>.md` for the biggest decision, let the `design-reviewer` subagent attack it, and record what you changed.

### Phase 2: the module's own harness (Lessons 2 to 5)

1. Add `labs/11-<your-service>/CLAUDE.md` with the rules that apply only to this service (for example: where HTTP code may live, how errors are returned). Claude Code loads it when it works in that folder, on top of the root `CLAUDE.md`.
2. Back the most important rule with a test (an `ArchitectureTest`, like Lesson 8), so it does not depend on the instructions being read.
3. Optional: a skill for the task you will repeat most (for example `/new-endpoint`), or a reviewer agent for the service's rules.

### Phase 3: build in small PRs (Lesson 7)

For each endpoint or feature: a branch, plan mode first, then implementation with tests, a review by `convention-reviewer`, a PR, CI green, merge. Keep each PR small enough to read in ten minutes. Write down what went wrong in each PR: it becomes input for phase 4.

### Phase 4: measure the harness (Lesson 9)

1. Write one eval task for the service: a feature the agent must add, in `labs/11-<your-service>/eval/TASK.md`, and grader rules for the service's conventions.
2. Run a baseline, then change one thing in the harness (a `CLAUDE.md` line, a hook, a Claude Code update), run again and compare.
3. Add the service to `labs/09-evals/MAINTENANCE.md`.

## Definition of done

- The service runs (`mvn -q -B verify` and a manual `curl` against each endpoint).
- `docs/` holds the requirements and at least one accepted ADR with review notes.
- The module's `CLAUDE.md` rules are each backed by a test, a hook or a grader rule.
- Every change came in through a PR with green CI.
- An eval baseline is recorded, and one harness change has been measured against it.

## Common mistakes

- **Starting with code.** The requirements and the first ADR decide what the harness must enforce.
- **One big PR.** Big PRs hide what the agent did wrong; small PRs teach you what to add to the harness.
- **Instructions without backing.** A rule only in `CLAUDE.md` is a wish, as Lesson 9 measured.
- **Letting scope grow.** Each new endpoint is a new ADR or it waits.

## Resources

- [Claude Code: how CLAUDE.md files are loaded](https://code.claude.com/docs/en/memory)
- [JDK HttpServer](https://docs.oracle.com/en/java/javase/21/docs/api/jdk.httpserver/com/sun/net/httpserver/HttpServer.html)
