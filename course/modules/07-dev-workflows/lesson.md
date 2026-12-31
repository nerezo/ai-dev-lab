---
id: 7
slug: dev-workflows
title: AI development workflows and CI
module: 7
duration_min: 120
prerequisites: [Lesson 3, Lesson 4, Lesson 6]
outcomes:
  - Describe a development loop in which an agent writes code and people and machines check it
  - Add a CI workflow that builds and tests every pull request
  - Run Claude Code non-interactively in CI with an explicit tool list, a turn limit and a cost limit
  - Decide which check belongs in CI, in a hook, in an AI review or with a person
tested_with:
  claude_code: "2.1.228"
  java: "21"
  claude_code_action: "v1"
lab: labs/07-dev-workflows
status: review
---

# Lesson 7: AI development workflows and CI

## Why it matters

Every guardrail you built so far lives in one place: a Claude Code session on your machine. A colleague without your hooks, a different agent (Lesson 10), or you at 2 a.m. editing by hand all skip them. A team needs checks that run on the shared copy of the code, for every change, whoever wrote it. That is [continuous integration](../../glossary.md) (CI). Once CI exists, an agent can also run there: as a reviewer on every pull request, or as a worker you hand an issue to.

## Concept

### The loop

A workflow that works well with agents has the same shape as a good team workflow, with clearer hand-offs:

```
issue / spec  ->  agent writes the change  ->  CI builds and tests  ->  AI review  ->  person reviews and merges
                  (local session or @claude)    (every PR)             (every PR)      (the only step that ships)
```

Three rules make it safe:

1. **The writer is not the reviewer.** A reviewer with a fresh context (a subagent, a CI job, a colleague) does not share the writer's assumptions. This is why Lesson 4's `convention-reviewer` starts with no history.
2. **Checks that matter run where nobody can skip them.** A hook is a fast warning for one person. CI is the gate for everyone.
3. **A person merges.** The agent proposes; tests and reviewers inform; the merge is a human decision.

### Where each check belongs

You now have five places to put a rule. Pick the cheapest one that cannot be skipped by the people (and agents) it must stop:

| Place | Runs | Who can skip it | Good for |
| --- | --- | --- | --- |
| `CLAUDE.md` | When Claude reads it | Claude, by ignoring it | Telling the agent what you want |
| Hook | In your Claude Code sessions | Anyone not in such a session | Fast feedback while the agent works |
| CI test | On every PR, on GitHub | Nobody, if the check is required | Rules a program can decide: build, tests, the config-record rule |
| AI review in CI | On every PR | Nobody, but it only comments | Rules that need reading: naming, Javadoc quality, design smells |
| Person | When someone reviews | – | Judgement: is this the right change? |

In the lab, the same bad class meets the CI test and the AI reviewer. The test catches one of its three problems with certainty. The reviewer catches the others, with judgement and a small cost per run.

### Claude Code in CI

The [Claude Code GitHub Action](https://code.claude.com/docs/en/github-actions) runs Claude Code on a GitHub machine. It has two modes:

- **Interactive:** no `prompt` in the workflow. Claude waits for `@claude` in an issue or PR comment, then does what the comment asks and replies there.
- **Automation:** the workflow gives a `prompt`. Claude runs on every matching event, for example every PR, without anyone asking.

Running unattended changes three things compared with your terminal:

- **No permission prompts.** Nobody is there to answer them, so the workflow lists the allowed tools up front with `--allowedTools`. This is Lesson 3's allow list, written for a job instead of a person.
- **Hard limits instead of attention.** `--max-turns`, the job's `timeout-minutes` and a `concurrency` group take the place of you watching and pressing Esc. This is the turn limit you wrote in Lesson 6.
- **The repository's own settings load.** `CLAUDE.md`, skills, subagents and hooks in `.claude/` all apply on the runner. That is useful (the reviewer reads your conventions) and needs care: a hook built for your laptop may do the wrong thing in CI, so the workflow can turn hooks off with `--settings '{"disableAllHooks": true}'`.

Credentials stay in a repository [secret](../../glossary.md), never in the workflow file. The action only runs a workflow file that matches the one on the default branch, so a pull request cannot rewrite its own reviewer.

## Lab

The lab is in [labs/07-dev-workflows](../../../labs/07-dev-workflows/README.md):

1. Add a CI workflow that runs `mvn -B -q verify` on every pull request.
2. Open a PR with a class that breaks three conventions and watch CI turn red.
3. Optional (costs a few cents per run): add a Claude review workflow and let it comment on the same PR. Without it, run the `convention-reviewer` subagent locally on the same file to see what a reader finds.

## Verify

- A PR that changes nothing in Java shows a green **CI / build** check.
- The Stopwatch PR shows a red **CI / build** check, failing in `ConventionsTest`.
- With part 3: the Stopwatch PR has one comment from the review workflow that lists the system-clock call and the missing Javadoc.

### Example results

On the Stopwatch PR, the CI build went red on 1 problem: the two loose constructor parameters (`ConventionsTest`). A local `convention-reviewer` run on the same file found 4: the package name (`demo` names no concept), the system-clock calls, the loose parameters, and the missing Javadoc. The Stop hook from Lesson 3 also reported the red build in that local session.

### Moving a rule from "review" to "CI"

When a reviewer keeps finding the same kind of problem, ask whether a program could decide it. If yes, it can move into CI and become certain:

| Rule | How CI could check it |
| --- | --- |
| No system clock | A fitness test that scans the classes for `System.currentTimeMillis`, `System.nanoTime` and `Instant.now()` calls, like `ConventionsTest` does for constructors |
| Javadoc on public API | Compile with `-Xdoclint:missing` and `-Werror` (maven-compiler-plugin `compilerArgs`) so missing Javadoc fails the build |
| Package names describe a concept | Hard for a program: keep it in review |

Each move costs a little build time and some false alarms to handle. Make it for rules that matter and come up often; leave rare or judgement rules to review.

## Common mistakes

- **Running the review on every push of every PR.** Use `paths:` and `concurrency` so only relevant changes are reviewed and an old review is cancelled when a new push arrives.
- **Giving the CI agent `Bash` with no pattern.** List exact commands such as `Bash(gh pr comment:*)`. The job reads text from pull requests, which anyone with access can write, so treat it like Lesson 5's prompt injection case.
- **Putting the API key in the workflow file.** Use `secrets.ANTHROPIC_API_KEY`.
- **Treating the AI review as a gate.** It comments; it can be wrong both ways. Gate on tests, inform with the review.
- **Forgetting that `.claude/` loads in CI.** Hooks, MCP servers and settings written for one laptop may not fit a runner.

## Summary

- CI is the guardrail nobody can skip; hooks are fast feedback for one person.
- An agent in CI needs everything a person would otherwise provide: an allow list, a turn limit, a timeout, and a secret instead of a login.
- Split the roles: an agent writes, tests and a separate reviewer check, a person merges.

## Homework

Close the loop. Add the `@claude` mentions workflow from the [action's examples](https://github.com/anthropics/claude-code-action/tree/main/examples) (`claude.yml`), with `--max-turns 20` in `claude_args`. Open an issue: "Add Javadoc to every public method in `labs/06-own-agent` that lacks it", and comment `@claude please do this`. Let Claude open the PR, let CI and the reviewer run, then review and merge it yourself. Note the cost of each run. Lesson 8 uses this loop for a design task.

## Resources

- [Claude Code GitHub Actions](https://code.claude.com/docs/en/github-actions)
- [claude-code-action examples](https://github.com/anthropics/claude-code-action/tree/main/examples)
- [Run Claude Code programmatically (headless)](https://code.claude.com/docs/en/headless)
- [GitHub Actions: workflow syntax](https://docs.github.com/en/actions/writing-workflows/workflow-syntax-for-github-actions)

<!-- Instructor notes: branch protection with required checks needs a paid GitHub plan on private repos; mention it as the step that turns CI from "visible" into "enforced". -->
