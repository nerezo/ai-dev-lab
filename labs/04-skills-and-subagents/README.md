# Lab 4: Skills and subagents

Lesson: [course/modules/04-skills-and-subagents/lesson.md](../../course/modules/04-skills-and-subagents/lesson.md)

Goal: turn a procedure you repeat in this repository into a skill, and a review you want done with fresh eyes into a subagent. You write both files yourself; this folder gives you the checks.

## Files

| File | Purpose |
| --- | --- |
| `check-new-lab.sh <NN-name>` | Checks what your `/new-lab` skill produced: module folder, pom, root `<modules>` entry, package folders, README, green build. |
| `samples/SlidingWindowCounter.java` | A class that breaks five of the conventions in `CLAUDE.md`. Food for your reviewer subagent. Not part of any module, so it never compiles. |

## Part 1: A skill for a repeated procedure

Every lab so far needed the same steps: a folder under `labs/`, a `pom.xml` with the parent and JUnit, an entry in the root `<modules>`, the `dev.nerezo.lab` package folders and a README. That is a procedure, so it belongs in a skill, not in `CLAUDE.md` (which loads in every session whether you need it or not).

1. Create `.claude/skills/new-lab/SKILL.md`. Start from this skeleton and fill in the TODOs:
   ```markdown
   ---
   name: new-lab
   description: TODO one sentence: what it does and when to use it
   argument-hint: "[NN-name]"
   disable-model-invocation: true
   ---

   Create the lab module labs/$ARGUMENTS.

   Current root modules:
   !`grep '<module>' pom.xml`

   Use this pom as the template:
   !`cat labs/02-context-engineering/pom.xml`

   Steps:
   1. TODO
   ...
   Finish by running labs/04-skills-and-subagents/check-new-lab.sh $ARGUMENTS and report its output.
   ```
   - `$ARGUMENTS` is replaced by what you type after the command.
   - A line starting with `` !`...` `` runs before Claude sees the skill; Claude reads the output, not the command. This is how a skill brings in fresh facts.
   - `disable-model-invocation: true` means only you can start it. Creating files and editing the root pom is a side effect; you decide when.
2. Start a new session, type `/` and find `new-lab` in the menu. Check `/context`: the skill costs nothing until you run it, because `disable-model-invocation` also keeps its description out of the context.
3. Run `/new-lab 99-demo`. All checks must pass.
4. Remove the demo: delete `labs/99-demo` and its `<module>` line, and confirm `mvn -q verify` is green.

## Part 2: A subagent for a fresh-eyes review

A subagent is a separate Claude with its own system prompt, its own tool list and an empty context. It gets one task, works, and returns only its summary to your session.

1. Create `.claude/agents/convention-reviewer.md`:
   ```markdown
   ---
   name: convention-reviewer
   description: TODO when Claude should delegate to it
   tools: Read, Grep, Glob
   ---

   TODO the system prompt: who it is, what it checks (point it at CLAUDE.md
   instead of copying the rules), what it must not do, and the exact shape of
   its report (one line per finding: file:line, rule, fix).
   ```
   - `tools` has no `Edit`, `Write` or `Bash`: the reviewer can look but not touch. That is enforced by Claude Code, not by the prompt.
2. Run `/agents` and check that `convention-reviewer` is listed. If it is not (for example because `.claude/agents/` did not exist when the session started), start a new session.
3. In a session, ask: *"Use the convention-reviewer subagent to review labs/04-skills-and-subagents/samples/SlidingWindowCounter.java."* The sample stays in this folder on purpose: under a lab's `src/` it would break the build, and the Stop hook from Lesson 3 would keep the session from ending.
4. Compare its report with the answer key below, and check in the transcript that it did not try to edit the file.

Answer key (5 findings): package `ratelimiter` instead of `ratelimit`; `System.currentTimeMillis()` instead of an injected `Clock`; public constructor with two loose parameters instead of a config record; no Javadoc on the public type and methods; shared mutable state (`ArrayDeque`) with no thread safety and no statement about it.

## Part 3: Compare

Note for each part what it cost and what it bought:

| | Context cost before use | Who starts it | Sees your conversation? | Can edit files? |
| --- | --- | --- | --- | --- |
| `/new-lab` skill | | | | |
| `convention-reviewer` subagent | | | | |

If you ask Claude to write these files for you, expect a permission prompt: `.claude/` is a protected path (Lesson 3).

Commit both files when they work. They are part of the repository's harness now, like `CLAUDE.md` and the hooks.
