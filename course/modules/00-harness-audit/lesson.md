---
id: 0
slug: harness-audit
title: Audit your current harness
module: 0
duration_min: 45
prerequisites: [Claude Code installed, at least one active project]
outcomes:
  - Know which layers make up a Claude Code configuration and where each one lives
  - Assess your own setup for gaps, risks and context waste
  - Produce a prioritized improvement list for the following modules
tested_with:
  claude_code: "2.1.228"
  java: "21"
lab: labs/00-harness-audit
status: review
---

# Lesson 0: Audit your current harness

## Why it matters

The same model gives very different results on different teams. The difference comes not from the model but from the setup around it: which instructions it reads, which tools it can reach, what stops it, and how it notices its own mistakes. We call that setup the [harness](../../glossary.md). You measure before you improve, so this lesson takes an inventory.

## Concept

A coding agent's harness answers four questions:

| Question | Layer | In Claude Code |
| --- | --- | --- |
| What does it know? | Instructions and memory | `CLAUDE.md` files (user, project, subdirectory) |
| What can it do? | Tools | Built-in tools, MCP servers, skills, subagents |
| What can't it do? | Boundaries | Permission rules (allow/deny), permission modes, sandbox |
| How does it notice mistakes? | Feedback | Hooks, tests, linters, CI |

`/hooks` lists the lifecycle events you can attach a hook to (about 30 in version 2.1.228, from `PreToolUse` and `PostToolUse` to `SessionStart`, `Stop` and `PreCompact`). An empty configuration is the usual starting point; Module 3 fills it.

Settings are layered: user level (`~/.claude/`), project level (`.claude/` in the repo, shared with the team) and local level (`.claude/settings.local.json`, not shared). The more specific level overrides the more general one. During the audit, note which level each setting comes from.

## Lab

1. Record the version:
   ```
   claude --version
   ```
2. List your user-level configuration:
   ```
   ls -la ~/.claude ~/.claude/{agents,commands,skills,plugins} 2>/dev/null
   cat ~/.claude/settings.json ~/.claude/CLAUDE.md 2>/dev/null
   ```
3. List connected MCP servers:
   ```
   claude mcp list
   ```
4. Open Claude Code in a project you use often and review the output of `/context`, `/permissions`, `/hooks` and `/memory`.
5. Write your findings into the assessment table in `labs/00-harness-audit/README.md`. Remove any secrets.

## Verify

- The "current state" column is filled in for all five layers.
- From `/context`, you know how much of the context window is used before you type anything, and which part of it you control (memory files, skills, MCP) versus what is fixed (system prompt, built-in tools).
- You have at least three concrete action items.

## Common mistakes

- Mixing up project-level and user-level settings: `/permissions` shows where each rule comes from.
- Reading `/skills` and `/context` as contradictory. `/skills` lists skills you installed; `/context` also counts skills bundled with Claude Code. "No skills found" next to "16 skills · 2.3k tokens" is normal.
- Ignoring allow rules you did not write. Desktop integrations such as computer use can add allow rules (clicking, typing, reading the clipboard) that then apply in every terminal session. Select a rule in `/permissions` to see which settings file it comes from.
- Forgetting auto-memory. When `/memory` shows "Auto-memory: on", Claude writes its own notes between sessions. Open the folder and read them: they are part of your harness, and nobody reviewed them.
- Assuming MCP servers are expensive in context. Recent Claude Code versions load MCP tool definitions on demand: in one audit, 108 tools cost 711 tokens. Check `/context` before pruning for context reasons; the stronger reason to prune is security (see below).
- Pasting tokens or keys into audit notes.
- Committing your personal audit to a shared repo. User-level settings often name your employer, internal hosts and repos; keep your filled-in assessment in a git-ignored `notes/` folder.
- Treating every connected app as harmless. A coding session that can read your mail or drive and also read untrusted web or repo content is a prompt-injection path; enable only what the task needs.

## Summary

- A harness answers four questions: what it knows, what it can do, what it can't do, how it notices mistakes.
- Settings are layered as user, project and local.
- The inventory decides what you improve in the following modules.

## Homework

Mark the context-related items on your action list. Module 2 (context engineering) starts from them.

## Resources

- [Claude Code features overview](https://code.claude.com/docs/en/features-overview)

<!-- Instructor notes: taught live (2026-12). Fill in tested_with from the audit output. -->
