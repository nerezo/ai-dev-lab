# Lab 7: AI development workflows and CI

Lesson: [course/modules/07-dev-workflows](../../course/modules/07-dev-workflows/lesson.md)

So far every guardrail ran on your laptop, inside a Claude Code session. This lab moves the checks to GitHub, where they run for every pull request, whoever or whatever wrote it.

| File | What it is |
| --- | --- |
| `workflows/ci.yml` | A GitHub Actions workflow that builds and tests every PR. Two TODOs. |
| `workflows/claude-review.yml` | A workflow that runs Claude Code in CI to review PRs against `CLAUDE.md`. One TODO. |
| `samples/Stopwatch.java` | A class that breaks three conventions, to open a "bad" PR with |

All commands run from the repository root. You need the GitHub CLI (`gh`) signed in, or you can do the GitHub steps in the browser.

## Part 1: a CI build for every pull request

1. Create a branch and copy the workflow into place:
   ```
   git switch -c lab7/ci
   mkdir -p .github/workflows
   cp labs/07-dev-workflows/workflows/ci.yml .github/workflows/ci.yml
   ```
2. Fill in the two TODOs in `.github/workflows/ci.yml`. A partly filled start:
   ```yaml
   jobs:
     build:
       runs-on: ubuntu-latest
       timeout-minutes: ...
       steps:
         ...
         - name: Build and test
           run: mvn -B ...
   ```
   What each part does: `on:` says when the workflow runs (every PR, and every push to `main`). `runs-on` is a fresh Linux machine that GitHub starts for each run and throws away after. `steps` run in order; `uses:` runs a ready-made action (check out the code, install Java 21), `run:` runs a shell command.
3. Commit, push and open a pull request:
   ```
   git add .github/workflows/ci.yml
   git commit -m "Add CI build"
   git push -u origin lab7/ci
   gh pr create --fill
   ```
4. Open the PR in the browser. Under the description you see a check called **CI / build**, first yellow (running), then green. Click **Details** to see the log of each step.
5. Merge the PR.

## Part 2: watch CI catch a broken rule

`samples/Stopwatch.java` breaks three conventions from `CLAUDE.md`: it reads the system clock, takes two loose constructor parameters instead of a config record, and has no Javadoc.

1. Put it in the lab 2 module, by hand, not through Claude:
   ```
   git switch main && git pull
   git switch -c lab7/bad-stopwatch
   mkdir -p labs/02-context-engineering/src/main/java/dev/nerezo/lab/demo
   cp labs/07-dev-workflows/samples/Stopwatch.java labs/02-context-engineering/src/main/java/dev/nerezo/lab/demo/
   git add labs/02-context-engineering && git commit -m "Add Stopwatch" && git push -u origin lab7/bad-stopwatch
   gh pr create --fill
   ```
2. Wait for the check. It turns red. Open **Details** and find the failing test: `ConventionsTest.publicConstructors_twoOrMoreNonClockParams_bundledIntoRecord`.
3. Answer in your notes: which of the broken rules did CI catch, and which did it miss? Why did your hooks from Lesson 3 not stop this file?
4. If you skip part 3, see what a reader finds instead: in a Claude Code session, ask *"Use the convention-reviewer subagent to review labs/02-context-engineering/src/main/java/dev/nerezo/lab/demo/Stopwatch.java"* and compare its findings with CI's.

Keep this PR open; part 3 uses it.

## Part 3 (optional): Claude as a reviewer in CI

The test catches one rule. The other two are rules a test cannot easily check but a reader can. Here Claude Code runs on the GitHub machine, reads the PR and posts a review, using the `convention-reviewer` subagent from Lesson 4.

This part calls the Claude API. A review of this small PR costs a few cents.

1. Install the [Claude GitHub App](https://github.com/apps/claude) on the `ai-dev-lab` repository, if it is not installed yet.
2. Add your API key as a repository secret named `ANTHROPIC_API_KEY`:
   ```
   gh secret set ANTHROPIC_API_KEY
   ```
   (`gh` asks for the value; paste the key. It is stored encrypted and never shown in logs.)
3. Copy the workflow and fill in its TODO (the reporting step in the prompt):
   ```
   git switch main && git pull
   cp labs/07-dev-workflows/workflows/claude-review.yml .github/workflows/claude-review.yml
   ```
   A partly filled start for the TODO:
   ```
   3. Write the subagent's report to /tmp/review.md, then post it with
      `gh pr comment ${{ github.event.pull_request.number }} --body-file /tmp/review.md`.
      Start the comment with "Convention review" and ...
   ```
4. Commit it **straight to `main`** and push. The action only runs a workflow file that is identical on `main`, so that a pull request cannot change its own reviewer.
5. Go back to the Stopwatch PR and push any small change to it (for example, add an empty line to `Stopwatch.java`), so the PR is updated and the review starts. In the PR's **Checks** tab you now see two checks: **CI / build** and **Claude convention review / review**.
6. When the review is done, a comment appears on the PR. Compare it with part 2: which rules did Claude find that the test did not?
7. Open the review run's log and look for the cost and the number of turns (search for `total_cost_usd` and `num_turns`). If the log does not show them, the Console's usage page shows the cost per day.
8. Close the Stopwatch PR without merging and delete its branch.

Read each line of `claude_args` in the workflow and be able to say why it is there:

- `--max-turns 15`: a hard stop, like `maxTurns` in your own agent from Lesson 6.
- `--allowedTools`: the job runs with no one to answer permission prompts, so everything it may do is listed up front. Nothing else runs. Note `Write(//tmp/**)` with two slashes: one slash would mean `tmp/` inside the project (Lesson 3), two mean the absolute path `/tmp`.
- `--settings '{"disableAllHooks": true}'`: your Stop hook would run `mvn verify` again here and, on a red PR, send Claude back three times to fix a build it is not allowed to change. The CI job already runs the build. The workflow author turns the hook off for this job; the agent cannot.

## Part 4 (homework): the whole loop

See the lesson's homework: an issue, `@claude` writes the change, CI and the reviewer check it, you merge.
