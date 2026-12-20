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
tested_with:
  claude_code: "2.1.228"
  java: "21"
lab: labs/02-context-engineering
status: draft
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

## Verify

- `~/.claude/CLAUDE.md` exists, is under 40 lines, and no promoted rule is still duplicated in a project memory folder.
- You have scores for runs A and B, and run B scores higher.
- For every rubric item run B still misses, you can say why: missing instruction, unclear instruction, or something instructions cannot enforce.

## Common mistakes

- Copying the rubric into `CLAUDE.md` word for word. It works for this task and teaches nothing about writing instructions for tasks you have not seen yet.
- Changing two things between runs (instructions and model, or instructions and prompt). Change one thing.
- Forgetting to commit before run B. The worktree is created from `HEAD`.
- Judging from one run. Agents vary between runs; for a decision that matters, run each side two or three times.
- Putting rules that must hold into `CLAUDE.md` only. If breaking it would be costly, back it with a permission rule or a hook.

## Summary

- Most of the context is fixed; the part you control is small, so every line in it should earn its place.
- Put each instruction at the narrowest scope that covers it, and delete what the code already says.
- Treat instruction changes like code changes: run the same task before and after, and score the result.

## Homework

List the rubric items that run B still missed and decide for each whether a hook, a permission rule or a test could enforce it. Module 3 starts from that list.

## Resources

- [Manage Claude's memory (CLAUDE.md, rules, auto memory)](https://code.claude.com/docs/en/memory)
- [Run Claude Code programmatically (headless mode)](https://code.claude.com/docs/en/headless)

<!-- Instructor notes: auto-memory keying surprised the first learner (~ vs ~/.claude). Show `ls ~/.claude/projects/` live. -->
