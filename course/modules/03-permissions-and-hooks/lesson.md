---
id: 3
slug: permissions-and-hooks
title: Permissions and hooks
module: 3
duration_min: 90
prerequisites: [Lesson 2]
outcomes:
  - Read and write permission rules, and predict which rule decides a tool call
  - Explain what permission rules can and cannot check
  - Write a hook, test it without the agent, and register it
  - Choose between an instruction, a permission rule, a hook and a test for a given rule
tested_with:
  claude_code: "2.1.228"
  java: "21"
lab: labs/03-permissions-and-hooks
status: review
---

# Lesson 3: Permissions and hooks

## Why it matters

In Lesson 2 instructions raised the score from 3 to 7, and a test in the build took it to 8. Instructions are advice: the agent can miss them or decide they do not apply. A test is enforcement, but it only speaks when someone runs the build, and the agent could edit it. This lesson covers the two mechanisms Claude Code itself enforces: permission rules, which decide whether a tool call may happen, and [hooks](../../glossary.md), which run your own code at fixed points in the agent's loop.

## Concept

### Four layers of control

| Layer | What it is | Can it see file content? | Who enforces it |
| --- | --- | --- | --- |
| Instructions (`CLAUDE.md`) | Text the model reads | n/a | The model, if it follows them |
| Permission rules | Allow, ask or deny a tool call by tool name and pattern | No | Claude Code |
| Hooks | Your program, run at lifecycle events, with the event as JSON | Yes | Claude Code runs it; your code decides |
| Tests and CI | Checks in the build | Yes | The build, for everyone |

A fifth layer, the OS-level sandbox, limits what any shell command can touch on disk and on the network. It is the backstop when the other layers miss something.

### Permission rules

A rule names a tool and, optionally, a pattern: `Bash(mvn *)`, `Read(./.env)`, `Edit(/labs/**/ConventionsTest.java)`, `mcp__github__.*`.

- **Order:** Claude Code checks deny rules first, then ask, then allow. The first match decides. A narrow allow rule cannot carve an exception out of a broad deny rule.
- **Scopes merge:** rules from user, project, local and managed settings and from CLI flags are combined. A deny anywhere wins.
- **Paths use gitignore syntax**, with four anchors: `//abs/path` (filesystem root), `~/path` (home), `/path` (relative to the settings file's project), `path` or `./path` (relative to the folder Claude was started in). In project settings, prefer `/path` so the rule does not depend on where the session started.
- **Modes** set the baseline for calls no rule covers: `default` (ask), `acceptEdits` (file edits in the project go through), `plan` (read-only), `auto` (a classifier decides), `dontAsk` (deny), `bypassPermissions` (allow). Deny rules hold in every mode.
- **Protected paths:** writes to the project's `.claude/` folder and to `~/.claude/` are prompted in default modes even when an allow rule matches, so the agent cannot quietly change its own settings or hooks.

What rules cannot do: look inside a file, or understand a shell command fully. `Bash(rm *)` does not match `sh -c "rm …"` or a script that deletes files. For content, use a hook or a test; for shell side effects, use the sandbox.

### Hooks

A hook has three parts:

1. **Event:** when it runs. The ones you will use most: `PreToolUse` (before a tool call; can block it), `PostToolUse` (after a successful tool call; can give feedback), `Stop` (when the agent is about to finish; can send it back to work), `SessionStart` and `UserPromptSubmit` (can add context).
2. **Matcher:** which calls of that event, by tool name. `Write|Edit` matches either tool; `mcp__github__.*` matches every tool of one MCP server.
3. **Handler:** what runs. Usually a shell command; Claude Code sends the event as JSON on its stdin, for example `{"tool_name":"Write","tool_input":{"file_path":"…"}}`.

The handler answers with its exit code:

| Exit code | Meaning | What the agent sees |
| --- | --- | --- |
| 0 | Fine | Nothing (stdout is shown only on a few events, such as `SessionStart`) |
| 2 | Problem | Your stderr. On `PreToolUse` the call is blocked; on `PostToolUse` the file is already written, and the message arrives next to the tool result |
| Anything else | The hook itself failed | A notice in the terminal; the action goes ahead |

For finer control a hook can print JSON instead, for example `{"decision":"block","reason":"…"}` or `additionalContext`.

Hooks run with your user's rights, on your machine. A hook in a repository you clone runs when you start Claude there, so read `.claude/settings.json` before trusting a new repo.

### Choosing the layer

| You want | Use |
| --- | --- |
| The agent to know a convention | Instruction |
| A file or command to be off limits | Deny rule (plus the sandbox for shell commands) |
| A risky command to need your yes | Ask rule |
| Immediate feedback on what the agent just wrote | `PostToolUse` hook |
| To stop a specific action before it happens, based on its content | `PreToolUse` hook |
| The agent not to finish until the build is green | `Stop` hook |
| The rule to hold for humans and CI too | Test in the build |

Most important rules end up in more than one layer. In this lab the convention lives in a test (the source of truth), the test is protected by a deny rule, and a hook runs the test early so the agent hears about a problem one file at a time instead of at the end.

## Lab

Follow `labs/03-permissions-and-hooks/README.md`:

1. Anchor the deny rules that protect `ConventionsTest` with a leading `/`, and check them in `/permissions`.
2. Run `test-hook.sh`, register `check-java.sh` as a `PostToolUse` hook for `Write|Edit`, confirm it in `/hooks`, and trigger it on purpose in a live session.
3. Rerun the Lab 2 task as run D and compare it with run C.

## Verify

- `test-hook.sh` prints three PASS lines.
- In a live session, writing a class that calls `System.currentTimeMillis()` produces the hook's message, and Claude fixes the class without being asked.
- You can name, from run D's transcript, the first point where the agent learned about a convention problem.

## Common mistakes

- A guard the agent can switch off. A bypass the agent can reach, such as a "skip" marker file the hook checks for, or a hook script the agent is allowed to edit, turns enforcement back into advice. Keep bypasses out of the agent's reach (an environment variable only you set, or none), and protect the hook files themselves, for example with `Edit(/.claude/hooks/**)` and `Write(/.claude/hooks/**)` deny rules.
- Personal instructions in a measurement. A rule in `~/.claude/CLAUDE.md` such as "confirm before non-trivial work" makes a headless run stop at its plan. `run-experiment.sh` excludes your personal instructions; check `changed_files` in `meta.txt` before you score a run.
- Expecting exit code 1 to block. Only exit code 2 blocks (or JSON that says so); any other non-zero code counts as a broken hook and the action goes ahead.
- Printing the message to stdout on `PostToolUse`. With exit 2 the agent reads stderr.
- Slow hooks on frequent events. A hook on every `Edit` that takes 30 seconds makes every edit take 30 seconds. Keep checks fast, filter early (this hook exits at once for non-Java files), or run them on `Stop`.
- Not testing the hook. A hook that crashes looks like a hook that found nothing. Test it with sample input before you register it.
- Unanchored path patterns in project settings. `labs/**` depends on the folder the session started in; `/labs/**` does not.
- Trusting a deny rule to stop shell commands that reach the same file another way. Combine it with the sandbox when it matters.

## Example results

The first learner's runs of the Lab 2 task (Claude Code 2.1.228, one run each):

| Run | Score | Turns | Cost | Time | First problem seen via |
| --- | --- | --- | --- | --- | --- |
| C: CLAUDE.md + ConventionsTest | 8/8 | 20 | $0.61 | 136 s | red `mvn verify` (a bug in the test itself) |
| D: C + PostToolUse hook | 8/8 | 17 | $0.46 | 100 s | none: the hook ran on every write and stayed silent |

The first attempt at run D wrote no code at all: the learner's personal `CLAUDE.md` asked for confirmation before non-trivial work, and a headless run has nobody to confirm. After the script was changed to exclude personal instructions, the rerun above scored 8/8.

What to take from it: the hook changed nothing here because the agent got the conventions right on the first write. A guard like this is insurance; it costs about 3 seconds per Java write when all is well and pays off on the run where the agent gets something wrong. D was also cheaper than C for reasons unrelated to the hook (C spent turns fixing its guard; C still had personal preferences loaded), so read the turn and cost difference as noise, not as a hook effect.

## Summary

- Permission rules gate tool calls by name and pattern; deny beats ask beats allow, in every scope and mode.
- Hooks run your code at fixed points and can block, give feedback or add context; exit code 2 is how a command hook says "no".
- Put each rule where it can be enforced, and back important ones in more than one layer.

## Homework

Write `.claude/hooks/verify-on-stop.sh`, a `Stop` hook that runs `mvn -q verify` before the agent may finish.

- Green build: exit 0, the agent stops.
- Red build: print the tail of Maven's output to stderr and exit 2, so the agent goes back to work with the error in front of it.
- A red build the agent cannot fix must not trap it. Claude Code's own cap (8 continuations in a row) resets whenever the agent calls a tool, and running `mvn` is a tool call, so keep your own counter per `session_id`. After 3 blocked stops, let the agent stop and tell the human with `{"systemMessage": "..."}` on stdout (on exit 0, stderr is not shown).
- Retrying with backoff makes sense only for failures outside the code, such as a dependency download. A compile error does not get better by waiting.

Test it without Claude: feed `{"session_id":"t1"}` on stdin with a green build (exit 0), then with a temporary file that does not compile (exit 2 three times, then the `systemMessage` and exit 0). Then register it under `Stop` in `.claude/settings.json` with a generous timeout (300 s) and watch it in a live session.

## Resources

- [Hooks reference](https://code.claude.com/docs/en/hooks)
- [Get started with hooks](https://code.claude.com/docs/en/hooks-guide)
- [Configure permissions](https://code.claude.com/docs/en/permissions)
- [Permission modes](https://code.claude.com/docs/en/permission-modes)

<!-- Instructor notes: the first learner expected a permission rule to check code content; start from that misconception. -->
