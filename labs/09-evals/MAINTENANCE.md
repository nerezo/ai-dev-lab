# Harness maintenance checklist

A harness is code: it drifts when Claude Code, the model, the repository or the team changes.
This checklist says what to re-check, and when. Fill in the TODOs for this repository (Lab 9, part 4).

## When something changes

| What changed                             | Re-run                                                                                                                                                           | Pass when                                                                                                                                           |
|------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------|
| `CLAUDE.md` edited                       | `labs/09-evals/run-eval.sh <name> 3`, compare with the last baseline in `report.py`                                                                              | mean score not lower, no rule drops by more than one run                                                                                            |
| A hook or permission rule changed        | `labs/03-permissions-and-hooks/test-hook.sh`, then one eval                                                                                                      | build and ConventionsTest pass; all test-hook.sh checks PASS (the hook still catches bad code); eval score not lower; permission denials not higher |
| Claude Code updated (`claude --version`) | `claude -v; labs/09-evals/run-eval.sh cc-<version> 3; python3 labs/09-evals/report.py baseline cc-<version>` (`<version>`: the number printed by `claude -v`)    | mean score not lower than baseline; mean turns within 16-29                                                                                         |
| The default model changed                | `labs/09-evals/run-eval.sh model-<name> 3; python3 labs/09-evals/report.py baseline model-<name>` (`<name>`: model id from the cost line of trace.py, or /model) | build passes in all runs; mean score not lower; mean cost compared with baseline; if OK, record a new baseline row                                  |
| A new lab or convention added            | `labs/09-evals/test-grader.sh; labs/09-evals/run-eval.sh <name> 3` after adding a grader rule and a fixture in the same PR                                       | test-grader.sh passes, including a fixture that breaks the new rule; the new rule passes in all eval runs                                           |

## Once a month

- [ ] `claude --version` matches `tested_with.claude_code` in the lessons, or the lessons are re-tested and updated.
- [ ] `/doctor` shows no warnings in this repository.
- [ ] `/hooks`, `/mcp` and `/agents` list exactly what `.claude/` and `.mcp.json` define.
- [ ] Every line of `CLAUDE.md` is still true, and each rule has a grader rule, a test or a hook behind it. Only the
  grader checks these, no test or hook: package name, test method names, Javadoc and thread-safety note, no new
  dependencies.
- [ ] `trace.py` on the last eval runs: permission denials are expected ones. A denial that repeats in most runs is a
  harness bug: allow the command or say in `CLAUDE.md` what to do instead (e.g. `.gitkeep` removal, `mvn ...; echo`),
  then re-run the eval.
- [ ] CI is green on `main`.
- [ ] `git worktree list` shows no leftover `ai-dev-lab-run-*` folders.

## Baselines

| Date       | Eval name | Commit  | Mean score | Mean turns | Mean cost (USD) | Note                           |
|------------|-----------|---------|------------|------------|-----------------|--------------------------------|
| 2027-01-01 | baseline  | 67e94a5 | 7.7        | 24         | 0.69            | first baseline; test_names 2/3 |
