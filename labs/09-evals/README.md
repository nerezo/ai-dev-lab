# Lab 9: Evals, observability and maintenance

In Lesson 2 you ran the same task against different harnesses and scored each run by hand against
the eight house conventions. That worked for four runs. It does not work for forty, and it does not
tell you whether a difference is real or luck. In this lab the Lesson 2 experiment becomes an
**eval**: a fixed task, run several times, graded by code, summarised in one table. Then you use it
the way a team would: to catch a regression, to see where an agent spends its turns, and to keep the
harness healthy over time.

The tools here are small Python 3 scripts (standard library only), like the MCP server in Lab 5:
they read text files and need no build. They do not follow the Java conventions in `CLAUDE.md`.

## Files

| File | What it does |
| --- | --- |
| `grade.py` | Grades one run folder (`diff.patch`, `commands.txt`) against the eight conventions. Rule 5 is yours to write. |
| `test-grader.sh` | Checks `grade.py` against hand-made runs in `fixtures/` whose right score is known. |
| `run-eval.sh` | Runs the Lab 2 task N times on the committed harness, grades each run, prints the report. |
| `report.py` | Puts one or more evals side by side: scores, pass rate per rule, turns, cost, time. |
| `trace.py` | Shows what the agent did in one run: each tool call, tokens, cost, permission denials. |
| `MAINTENANCE.md` | A checklist for keeping the harness healthy. Part of it is yours to fill in. |

Results go to `notes/` (git-ignored), next to the Lab 2 runs.

## Part 1: write the grader's missing rule

1. Read `grade.py`. Each rule is one small function that gets the lines the agent added, per file, and returns `True` or `False`.
2. Run the checks. Three of four fail, because rule 5 is missing:
   ```
   labs/09-evals/test-grader.sh
   ```
3. Write `rule_test_names`: every method after an `@Test` line must be named `method_condition_expected`, three lowerCamelCase parts joined by underscores. The comment in the function has the pattern to finish and the line that finds a method name.
4. Run `test-grader.sh` until it prints `All checks passed`.
5. Grade your own Lab 2 runs, which are still in `notes/`:
   ```
   for run in C D; do python3 labs/09-evals/grade.py notes/02-context-engineering/$run; done
   ```
   Compare with the scores you gave by hand in Lesson 2. Where they differ, read the diff and decide who was right: you or the grader.

## Part 2: a baseline, then a deliberate regression

Each run is a real headless Claude Code session, 1 to 3 minutes and about as much usage as one Lab 2
run. If `ANTHROPIC_API_KEY` is set in your shell, `claude -p` bills it instead of your plan; `unset` it
first if you want to use your plan.

1. Measure the harness as it is on `main`, three runs:
   ```
   labs/09-evals/run-eval.sh baseline 3
   ```
2. Break the harness on purpose, on a throwaway branch (the runs use the committed state):
   ```
   git switch -c eval/no-record-rule
   ```
   Delete the "Configuration ... is passed as one `record`" line from `CLAUDE.md`, and commit.
3. Run the same eval on the broken harness and compare:
   ```
   labs/09-evals/run-eval.sh no-record 3
   python3 labs/09-evals/report.py baseline no-record
   ```
4. Answer: did the eval catch the regression? Which rule moved, and by how much? Did anything else move that you did not change? With three runs, how sure are you?
5. Go back and delete the branch: `git switch main && git branch -D eval/no-record-rule`.

## Part 3: look inside a run

1. Trace one baseline run:
   ```
   python3 labs/09-evals/trace.py notes/02-context-engineering/baseline-1
   ```
2. Answer from the output: how many tool calls were there, and how many were denied? Which command did the agent want that the harness did not allow? How much of the input came from the cache?
3. Optional, OpenTelemetry: Claude Code can also export metrics such as `claude_code.token.usage` and `claude_code.cost.usage`. To see them without a collector, print them to the terminal:
   ```
   CLAUDE_CODE_ENABLE_TELEMETRY=1 OTEL_METRICS_EXPORTER=console OTEL_METRIC_EXPORT_INTERVAL=5000 \
     claude -p "Name the labs in this repository in one line." > notes/09-evals/otel.txt 2>&1
   grep -A5 "claude_code.token.usage" notes/09-evals/otel.txt
   ```
   If nothing shows, add `--debug-file notes/09-evals/debug.log` and look for `[3P telemetry]` lines. A team sends the same data to a collector (`OTEL_METRICS_EXPORTER=otlp`) and watches it on a dashboard.

## Part 4: the maintenance checklist

`labs/09-evals/MAINTENANCE.md` is the routine a team follows so the harness does not rot: for each kind of change, which check to re-run and what result counts as a pass; a short monthly check; and a table of baselines to compare with. Fill it in from what you measured in parts 2 and 3.

1. In `labs/09-evals/MAINTENANCE.md`, "When something changes": fill in one row at a time. For each row, ask: if this changed tomorrow, which command would tell me whether the harness still works, and which number would I compare? The `CLAUDE.md edited` row is filled in as an example.
2. In the same file, "Once a month": replace each TODO with what you would actually do, using your trace from part 3 (for example, which `CLAUDE.md` lines have no test or hook behind them).
3. Add your baseline from part 2 as a row in "Baselines", and delete the example TODO row.
4. Commit both files you changed in this lab, `labs/09-evals/grade.py` and `labs/09-evals/MAINTENANCE.md`, and open a PR.
