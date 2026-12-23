# Lab 10: Same task, other harnesses

Goal: run the Lab 2 task with OpenCode and Antigravity CLI, and find out which parts of your Claude Code setup carry over to another harness and which silently disappear.

> This README and the Lab 2 rubric are the answer key. `run-tool.sh` deletes both from the throwaway worktree.

## What each tool reads

Checked against the official docs on 2026-12-23.

| | Claude Code | OpenCode 2.x | Antigravity CLI (`agy`) |
| --- | --- | --- | --- |
| Project instructions | `CLAUDE.md` | `AGENTS.md`; `CLAUDE.md` if a folder has no `AGENTS.md` | `AGENTS.md`, `GEMINI.md`, `.agents/rules/*.md`; not `CLAUDE.md` |
| Personal instructions | `~/.claude/CLAUDE.md` | `~/.config/opencode/AGENTS.md`, else `~/.claude/CLAUDE.md` | `~/.gemini/AGENTS.md`, `~/.gemini/GEMINI.md` |
| Permission rules | `.claude/settings.json`: deny beats ask beats allow | `opencode.json`: ordered list, last match wins | `~/.gemini/antigravity-cli/settings.json`: deny beats ask beats allow |
| Default for shell commands | Ask | Allow | Ask |
| Headless run | `claude -p` | `opencode run` | `agy -p` |

## Setup

1. Install both tools:
   ```
   npm install -g @opencode/cli
   curl -fsSL https://antigravity.google/cli/install.sh | bash
   ```
   The npm package `opencode-ai` is the older 1.x line. Remove it first if you have it.
2. Start `opencode` in this repo, run `/connect` to add a provider and `/models` to see what you can use. Then quit.
3. Start `agy` in this repo, sign in with a personal Google account and trust the folder. Open `/config` and review the data collection setting. Then quit.
4. List the model names for the script:
   ```
   opencode models
   agy models
   ```

Free models can have their own data terms. Read them before you use one on code you cannot share.

## Experiment

The script takes a tool, a label and an optional model. Use the same model for every run of one tool.

1. Predict first. The repo has a `CLAUDE.md` and no `AGENTS.md`. Which tool will follow the conventions, and which rubric items will the other one miss?
2. Run both tools on the repo as it is:
   ```
   labs/10-other-harnesses/run-tool.sh opencode A <provider/model>
   labs/10-other-harnesses/run-tool.sh agy A <model>
   ```
3. Score both runs with the rubric in [Lab 2](../02-context-engineering/README.md). Evidence is in `notes/10-other-harnesses/<tool>-<label>/`.
4. Make the instructions portable on a new branch: move the content of `CLAUDE.md` to `AGENTS.md`, and leave this single line in `CLAUDE.md` so Claude Code imports it:
   ```
   @AGENTS.md
   ```
5. Commit, because the script runs from `HEAD`. Then run both tools again with label `B` and score them.

## Results

Fill in your own copy in `notes/` (git-ignored).

| Run | Model | Score (/8) | Time (s) | Build | Notes |
| --- | --- | --- | --- | --- | --- |
| opencode-A | | | | | |
| agy-A | | | | | |
| opencode-B | | | | | |
| agy-B | | | | | |

## Reading the results

- Compare A with B inside one tool. That isolates the instructions.
- Do not read a gap between two tools as "this harness is better" when the models differ too.
- One run per cell is an anecdote. Repeat a run before you decide anything on it.
- An `agy` run can exit with 0 even when an action was refused. Check `stderr.log`.
- If `commands.txt` is empty, search `transcript.jsonl` for `mvn` before you score rubric item 7.

## The guard does not travel

`.claude/settings.json` stops Claude Code from editing `ConventionsTest.java`. The other two tools never read that file, so `run-tool.sh` restates the rule in each tool's own format. When you use either tool outside this script, that protection is gone until you configure it.

## Resources

- [OpenCode: instructions](https://opencode.ai/docs/rules/)
- [OpenCode: CLI commands](https://opencode.ai/docs/cli/commands/)
- [Antigravity: rules](https://antigravity.google/docs/rules.md)
- [Antigravity: headless mode](https://antigravity.google/docs/cli/headless.md)
- [Antigravity: permissions](https://antigravity.google/docs/permissions.md)
