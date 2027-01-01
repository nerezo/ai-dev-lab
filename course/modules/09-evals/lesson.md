---
id: 9
slug: evals
title: Evals, observability and maintenance
module: 9
duration_min: 120
prerequisites: [Lesson 2, Lesson 3, Lesson 7]
outcomes:
  - Turn a hand-scored experiment into an eval: a fixed task, repeated runs and a grader in code
  - Use an eval to tell whether a harness change helped, hurt or did nothing
  - Read what an agent did in a run: tool calls, tokens, cost and permission denials
  - Keep a harness healthy with a short, written maintenance routine
tested_with:
  claude_code: "2.1.228"
  java: "21"
lab: labs/09-evals
status: review
---

# Lesson 9: Evals, observability and maintenance

## Why it matters

Every earlier lesson changed the harness: a line in `CLAUDE.md`, a hook, a permission rule, a subagent. Each time you asked "did it help?" and answered from one or two runs you scored by hand. That is fine for learning and wrong for a team. Agents are not deterministic, so one run proves little. Hand scoring is slow and drifts with your mood. And the harness keeps changing under you: Claude Code updates every week, models change, the repository grows. Without a way to measure, you will not notice when a harness stops working.

## Concept

### An eval is a test for the harness

A unit test checks code. An **eval** checks the whole system that writes the code: model, instructions, tools and guards together. It has four parts:

| Part | In this course |
| --- | --- |
| A fixed task | `labs/02-context-engineering/TASK.md`, the token-bucket limiter |
| A fixed environment | a throwaway worktree at a commit, personal settings excluded (`run-experiment.sh`) |
| A grader | `labs/09-evals/grade.py`: the eight house conventions as code |
| Repetition and a summary | `run-eval.sh` runs N times, `report.py` shows means and pass rates |

### Graders: code first

A grader can be code (grep a diff, run the build), a model (a second agent judges the result), or a person. Use code for everything code can decide, because it is free, fast and gives the same answer twice. Keep model judges for what code cannot decide, such as "is this Javadoc useful", and check them against your own judgement on a few runs first. Test the grader itself: `test-grader.sh` feeds it runs whose right score you know, so a bug in the grader shows up as a failing check, not as a wrong conclusion.

### One run is an anecdote

The same harness can score 6 on one run and 8 on the next. So:

- Run each variant several times (3 is the minimum for a lab, teams use 10 or more).
- Look at the **lowest** score and the **pass rate per rule**, not only the mean. A rule that passes 2 of 3 times is a rule the agent does not reliably know.
- Change one thing at a time, and commit it, so the eval measures exactly that change.
- Look at cost and turns too. A harness that keeps the score but doubles the turns got worse.

### Observability: what happened inside a run

A score says what came out, not why. Claude Code gives you three views of a run:

| View | Where | Good for |
| --- | --- | --- |
| The transcript | `claude -p --output-format stream-json` (what `run-experiment.sh` saves), or the session files in `~/.claude/projects/` | every tool call, in order; which ones failed or were denied |
| The result summary | the last `result` event: `num_turns`, `total_cost_usd`, `usage`, `modelUsage`, `permission_denials` | tokens (including the cache), cost per model, what the harness refused |
| OpenTelemetry | `CLAUDE_CODE_ENABLE_TELEMETRY=1` and an exporter (`console`, `otlp`, `prometheus`) | the same numbers across many sessions and people, on a dashboard |

Prompt and tool contents are left out of telemetry unless you switch them on (`OTEL_LOG_USER_PROMPTS`, `OTEL_LOG_TOOL_DETAILS`), because they can hold source code and secrets.

`trace.py` prints the first two views for one run. In the first run of this lab, a quarter of the agent's tool calls were denied: it wanted `mkdir`, `rm` and `find`, which the experiment did not allow. Each denial cost a turn. That is a harness finding no score would have shown.

### Maintenance: a harness rots

| What drifts | Symptom | Check |
| --- | --- | --- |
| Claude Code | new defaults, renamed settings, new hook events | `claude --version` against `tested_with`; re-run the eval after an update |
| The model | different habits, different cost | re-run the eval; compare turns and cost, not only score |
| `CLAUDE.md` | lines nobody needs, lines that are no longer true | for each line: does a test, hook or grader rule back it? Delete lines that do nothing |
| Permissions and hooks | denials that waste turns, hooks that no longer fire | `trace.py` denials; `/hooks`, `test-hook.sh` |
| The grader | conventions the grader does not know | a new convention gets a grader rule in the same PR |

Write the routine down (`MAINTENANCE.md`), so it happens when you are busy too.

## Lab

The lab is in [labs/09-evals](../../../labs/09-evals/README.md):

1. Write the grader's missing rule (test names) and prove it with `test-grader.sh`; re-grade your Lesson 2 runs.
2. Run a baseline eval, break the harness on purpose on a branch, run it again and compare.
3. Trace a run: tool calls, denials, tokens, cost. Optionally see the OpenTelemetry metrics.
4. Fill in the maintenance checklist with your baseline.

## Verify

- `labs/09-evals/test-grader.sh` prints `All checks passed`.
- `report.py baseline no-record` shows both evals side by side, and you can say which rule the regression moved, if any.
- `MAINTENANCE.md` has no TODOs left and one baseline row.

## Example results

From the first run of this lab (Claude Code 2.1.228, Sonnet 5, 3 runs per eval):

| Eval | Mean score | Lowest | Weak rule | Mean turns | Mean cost (USD) |
| --- | --- | --- | --- | --- | --- |
| `baseline` (harness on `main`) | 7.7 | 7 | test_names 2/3 | 24 (16-29) | 0.69 (0.44-0.85) |
| `no-record` (record rule deleted from `CLAUDE.md`) | 7.7 | 7 | test_names 2/3 | 23 | 0.58 |

What the runs showed:

- **The grader was stricter than the human.** Re-grading the Lesson 2 runs, it scored one run 7 that had been scored 8 by hand: one test name had two parts instead of three.
- **One rule is unreliable, and it is the one nothing enforces.** Test names passed 2 of 3 times in both evals. No test or hook checks them; only `CLAUDE.md` asks for them.
- **The "regression" was not one.** Deleting the record rule from `CLAUDE.md` changed nothing, because `ConventionsTest` and the PostToolUse hook still enforce it. The eval did its job: it showed that this line buys nothing measurable.
- **Variance is large.** The same harness took 16 to 29 turns and $0.44 to $0.85. The $0.11 difference between the two evals is inside that range, so it is not a result.
- **The trace explained the spread.** The 29-turn run explored other labs for examples and had 8 permission denials; the 16-turn run went straight to the task and had 3. Two denials repeated in every run: removing `.gitkeep` files and `mvn ...; echo "EXIT:$?"` (a second command after `;` is not covered by `Bash(mvn *)`). Those are harness bugs, and the homework.

## Common mistakes

- **Trusting one run.** Variance between runs of the same harness is often larger than the effect you are looking for.
- **Looking only at the score.** Other guards (a test, a hook) can keep the score up while turns and cost go up. The eval still caught something: read all of the table.
- **Measuring uncommitted changes.** The runs use the committed state; an edit you did not commit is not in the eval.
- **An untested grader.** A grader bug looks exactly like an agent bug. Give the grader known inputs first.
- **Calling noise a result.** Compare a difference with the spread inside one eval before you believe it.
- **Grading what the model wrote about its work.** Grade the diff and the commands, not the final message: "All tests pass" is a claim, `mvn verify` is evidence.

## Summary

- An eval is a fixed task, a fixed environment, a grader in code and repetition. It turns "I think it helped" into a table.
- Read the transcript and the result summary to see where turns, tokens and money went; use OpenTelemetry to see it across a team.
- A harness needs maintenance like any code: written triggers, a monthly check and a baseline to compare with.

## Homework

Fix the denials you found in part 3. Decide which of the denied commands the agent should be allowed (and which it should not), change the allowed tools in `run-experiment.sh` on a branch, commit, and run a new eval. Use `report.py` to show whether turns and cost went down without the score going down.

## Resources

- [Claude Code: monitoring with OpenTelemetry](https://code.claude.com/docs/en/monitoring-usage)
- [Claude Code: headless mode and output formats](https://code.claude.com/docs/en/headless)
- [Claude Code: managing costs](https://code.claude.com/docs/en/costs)
- [Anthropic: define success criteria and build evaluations](https://platform.claude.com/docs/en/test-and-evaluate/develop-tests)
