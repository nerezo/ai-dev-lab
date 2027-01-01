# Harness maintenance checklist

A harness is code: it drifts when Claude Code, the model, the repository or the team changes.
This checklist says what to re-check, and when. Fill in the TODOs for this repository (Lab 9, part 4).

## When something changes

| What changed | Re-run | Pass when |
| --- | --- | --- |
| `CLAUDE.md` edited | `labs/09-evals/run-eval.sh <name> 3`, compare with the last baseline in `report.py` | mean score not lower, no rule drops by more than one run |
| A hook or permission rule changed | `labs/03-permissions-and-hooks/test-hook.sh`, then one eval | TODO |
| Claude Code updated (`claude --version`) | TODO | TODO |
| The default model changed | TODO | TODO |
| A new lab or convention added | TODO: which grader rule or test covers it? | TODO |

## Once a month

- [ ] `claude --version` matches `tested_with.claude_code` in the lessons, or the lessons are re-tested and updated.
- [ ] `/doctor` shows no warnings in this repository.
- [ ] `/hooks`, `/mcp` and `/agents` list exactly what `.claude/` and `.mcp.json` define.
- [ ] Every line of `CLAUDE.md` is still true, and each rule has a grader rule, a test or a hook behind it. TODO: list the lines that have none.
- [ ] `trace.py` on the last eval runs: permission denials are expected ones. TODO: what you do with unexpected ones.
- [ ] CI is green on `main`.
- [ ] TODO: one check of your own.

## Baselines

| Date | Eval name | Commit | Mean score | Mean turns | Mean cost (USD) | Note |
| --- | --- | --- | --- | --- | --- | --- |
| TODO | baseline | TODO | TODO | TODO | TODO | first baseline |
