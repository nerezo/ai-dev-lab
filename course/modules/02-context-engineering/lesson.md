---
id: 2
slug: context-engineering
title: Context engineering
module: 2
duration_min: 90
prerequisites: [Lesson 0]
outcomes:
  - Know every source that puts text into the agent's context, and which ones you control
  - Decide where an instruction belongs: user CLAUDE.md, project CLAUDE.md, a path-scoped rule, a skill, or nowhere
  - Turn scattered auto-memory notes into a short personal CLAUDE.md
  - Measure the effect of a CLAUDE.md change with a repeatable before/after experiment
  - Back a convention that instructions cannot hold with a test, and protect that test from the agent
tested_with:
  claude_code: "2.1.228"
  java: "21"
lab: labs/02-context-engineering
status: review
---

# Lesson 2: Context engineering

## Why it matters

The model knows nothing about your team when a session starts. Everything it will do right or wrong depends on what lands in its [context window](../../glossary.md): your instructions, notes from past sessions, the files it reads. Context engineering is choosing that text on purpose: the right facts, loaded at the right moment, with as little noise as possible.

The usual failure is not a full context window. Modern windows hold hundreds of thousands of tokens. The failure is a context that is missing the one convention that matters, or buries it under stale and contradictory notes.

## Concept

### Where context comes from

| Source | Loaded | You control it? |
| --- | --- | --- |
| System prompt and built-in tool definitions | Always | No |
| `~/.claude/CLAUDE.md` (user instructions) | Every session, every project | Yes |
| `CLAUDE.md` in the repo root and parent folders (project instructions) | Every session in that project | Yes, shared with the team |
| `CLAUDE.md` in subfolders, `.claude/rules/*.md` with `paths:` | When the agent touches matching files | Yes |
| [Auto-memory](../../glossary.md) (`~/.claude/projects/<project>/memory/`) | Start of `MEMORY.md` every session | Claude writes it; you review it |
| Skill descriptions | Always (short); full skill on demand | Yes (Module 4) |
| MCP tool names | Always (short); full definitions on demand | Yes (Module 5) |
| Files read, command output, the conversation | As the session goes | Partly |

Run `/context` at the start of a session to see the split. In a typical setup the fixed part is around 30k tokens and the part you control is a few thousand.

### Auto-memory is keyed by project

Each project gets its own memory folder. Inside a git repository the key is the repository, so all subfolders and worktrees share one memory. Outside a repository the key is the folder you started Claude in: a session started in `~` and one started in `~/.claude` see different memories. Starting Claude in your home folder for project work scatters notes where the next project session will never load them.

### Where an instruction belongs

| Kind of instruction | Put it in |
| --- | --- |
| How you like to work, in any project (language, review habits, "ask before push") | User `CLAUDE.md` |
| Build and test commands, layout, team conventions, gotchas | Project `CLAUDE.md` |
| Conventions for one part of the code (e.g. only `*Test.java`) | `.claude/rules/` file with `paths:` |
| A multi-step procedure used now and then (release, migration) | A skill (Module 4) |
| Something that must never happen | A permission rule or hook (Module 3). Instructions are advice, not enforcement. |
| Anything the code, the build file or `git log` already says | Nowhere |

### Writing instructions that work

- Lead with commands the agent needs: build, test one module, run the app.
- Write what is not obvious from the code. "We use JUnit 5" is visible in the POM; "test names follow `method_condition_expected`" is not.
- One instruction per line, in the imperative, with an example when the rule is about form.
- Keep each file under about 200 lines. Longer files cost context and lower adherence.
- Remove contradictions. When two lines disagree, the agent may follow either.
- Review auto-memory: notes that recorded a temporary state ("deploy pending") turn into wrong instructions once the state changes.

### Measure, don't guess

A CLAUDE.md change is a change to a system, so test it like one: same task, same model, fresh session, before and after, scored against a fixed rubric. Run it headlessly (`claude -p`) in a throwaway git worktree so both runs start from an identical repo and the agent cannot see the rubric.

## Lab

### Part 1: Personal instructions from your auto-memory

1. List the preference notes Claude has collected about you across projects:
   ```
   cat ~/.claude/projects/*/memory/feedback_*.md
   ```
2. Sort each note into one of three groups: general preference (any project), project-specific, or outdated.
3. Write the general ones into `~/.claude/CLAUDE.md`. Aim for 20 to 40 lines. Group them under headings such as Communication, Working style, Verification, Safety.
4. Delete the notes you promoted from each project's `memory/` folder and remove their lines from that folder's `MEMORY.md`, so the same rule does not live in two places.
5. Start a new session and run `/context`. Memory files should have grown by a few hundred tokens, not thousands.

### Part 2: Before/after experiment on project instructions

The lab module holds a task (`TASK.md`) and a script that runs it in a throwaway worktree. The lab README holds the team's conventions as a scoring rubric; the script hides it from the agent.

1. Run the baseline with the repo as it is:
   ```
   labs/02-context-engineering/run-experiment.sh A
   ```
2. Score run A against the rubric in `labs/02-context-engineering/README.md`, using the files in `notes/02-context-engineering/A/`.
3. Improve the project `CLAUDE.md` so that a new teammate (human or agent) would follow the conventions without being told. Do not paste the rubric table; write instructions. Commit the change, because the script runs from `HEAD`.
4. Run the same task again:
   ```
   labs/02-context-engineering/run-experiment.sh B
   ```
5. Score run B and compare score, turns, cost and time.

### Part 3: Enforce what instructions could not

Some rules depend on a design decision the agent may not make ("configuration is a record" only helps if the agent decides there is a configuration object). Move such a rule from advice to the build.

1. Write the rule as a sentence a program can answer yes or no to. For example: *a public constructor of a public, non-record class that takes two or more parameters other than `Clock`, none of them a record, is a violation.*
2. Implement it as a test in the lab module (`src/test/java/dev/nerezo/lab/ConventionsTest.java`). Without new dependencies you can walk `target/classes` with `Files.walk`, load each class with `Class.forName` and inspect `getConstructors()`. ArchUnit expresses the same rule more cleanly if your team accepts the dependency.
3. Check that the test fails against run B's code (`git apply notes/02-context-engineering/B/diff.patch`, `mvn -q verify`), then remove B's code again.
4. Protect the test. A guard the agent can edit is only advice. Permission rules cannot read file content, but they can match a path:
   ```json
   "deny": ["Edit(labs/**/ConventionsTest.java)", "Write(labs/**/ConventionsTest.java)"]
   ```
5. Commit and run the task once more:
   ```
   labs/02-context-engineering/run-experiment.sh C
   ```
6. Read `transcript.jsonl`: did the agent read the test, hit a red build, and how did it recover?

## Example results

One run per configuration, Claude Code 2.1.228, same task and model:

| Run | What changed | Score | Turns | Cost (USD) | Time (s) |
| --- | --- | --- | --- | --- | --- |
| A | Minimal `CLAUDE.md` | 3/8 | 13 | 0.32 | 58 |
| B | Conventions written into `CLAUDE.md` | 7/8 | 19 | 0.49 | 105 |
| C | B + `ConventionsTest` in the build | 8/8 | 20 | 0.61 | 136 |

What the runs showed:

- Run A wrote good code (it even built its own fake clock for testing) but not the team's code. The model knows engineering; it does not know your decisions.
- Run B followed every instruction that stood on its own and missed the one that depended on a design decision (the config record).
- Run C read `ConventionsTest` while exploring the repo and designed with a record from the start: a test is also context, and a concrete one. Its first build was still red, because the test flagged the record's own constructor. The agent fixed the test by exempting records. The fix was right, but it shows why step 4 of Part 3 matters: with the deny rule in place, the agent would have had to stop and report the bug instead of changing the rule it was being checked against.
- Every layer raised quality and cost. Following conventions means more tests, more Javadoc and more build runs.

## Verify

- `~/.claude/CLAUDE.md` exists, is under 40 lines, and no promoted rule is still duplicated in a project memory folder.
- You have scores for runs A, B and C, and each scores at least as high as the one before.
- `ConventionsTest` fails on code that breaks the rule and passes on code that follows it, and `/permissions` shows the deny rules for it.
- For every rubric item run B still misses, you can say why: missing instruction, unclear instruction, or something instructions cannot enforce.

## Common mistakes

- Letting personal instructions into a measurement. `~/.claude/CLAUDE.md` loads in every session, headless runs included. A personal rule such as "confirm before non-trivial work" can make a headless run stop and wait for an answer that never comes. `run-experiment.sh` excludes your personal instructions with `claudeMdExcludes`; the example runs B and C in this lesson were recorded before that fix, with the author's personal preferences loaded.
- Copying the rubric into `CLAUDE.md` word for word. It works for this task and teaches nothing about writing instructions for tasks you have not seen yet.
- Changing two things between runs (instructions and model, or instructions and prompt). Change one thing.
- Forgetting to commit before run B. The worktree is created from `HEAD`.
- Judging from one run. Agents vary between runs; for a decision that matters, run each side two or three times.
- Putting rules that must hold into `CLAUDE.md` only. If breaking it would be costly, back it with a test, a permission rule or a hook.
- Writing an enforcement test without testing the test. A rule that forbids loose constructor parameters will also catch the record you want people to use, unless you exempt it.
- Leaving the guard editable. If the agent may edit the test that checks it, a red build can be "fixed" by weakening the rule.
- Expecting a permission rule to check code. Permission rules match tool names, commands and paths, never file content. For content, use a test or a hook.

## Summary

- Most of the context is fixed; the part you control is small, so every line in it should earn its place.
- Put each instruction at the narrowest scope that covers it, and delete what the code already says.
- Treat instruction changes like code changes: run the same task before and after, and score the result.
- Instructions are advice. A test in the build is enforcement, and the test itself needs protecting.

## Homework

`ConventionsTest` only runs when someone runs the build. Think about how the agent could get the same feedback the moment it writes a `.java` file, before it moves on. Module 3 starts from that question.

## Resources

- [Manage Claude's memory (CLAUDE.md, rules, auto memory)](https://code.claude.com/docs/en/memory)
- [Run Claude Code programmatically (headless mode)](https://code.claude.com/docs/en/headless)

<!-- Instructor notes: auto-memory keying surprised the first learner (~ vs ~/.claude); show `ls ~/.claude/projects/` live. First learner's CLAUDE.md draft patched run A's symptoms ("use Clock instead of LongSupplier"); review drafts for rules written from the agent's point of view. First learner first reached for a permission rule to check code content; use that to introduce hooks. -->
