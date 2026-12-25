---
id: 4
slug: skills-and-subagents
title: Skills and subagents
module: 4
duration_min: 90
prerequisites: [Lesson 3]
outcomes:
  - Decide whether guidance belongs in CLAUDE.md, a skill or a subagent
  - Write a skill with arguments and dynamic context, and control who can invoke it
  - Write a subagent with a restricted tool list and a clear report format
  - Check the output of a skill with a script instead of by eye
tested_with:
  claude_code: "2.1.228"
  java: "21"
lab: labs/04-skills-and-subagents
status: review
---

# Lesson 4: Skills and subagents

## Why it matters

`CLAUDE.md` loads in every session, so everything in it costs context all the time. Lesson 2 showed that conventions earn that place. A procedure you run once a week does not: it belongs in a [skill](../../glossary.md), which costs almost nothing until it runs. And some work is better done by a second agent that starts clean, sees only what it needs and cannot touch what it should not: a [subagent](../../glossary.md).

## Concept

### Skills

A skill is a folder with a `SKILL.md` file: YAML frontmatter, then instructions in Markdown.

- **Where:** `.claude/skills/<name>/` in a repository (shared with everyone who clones it) or `~/.claude/skills/<name>/` (yours, every project). Plugins can ship skills too.
- **How it loads:** Claude sees only the `description` of each skill in its context. The full text loads when the skill is invoked, by you with `/name` or by Claude when your request matches the description. So the description decides when a skill fires; write it as "what it does, and when to use it".
- **Who may invoke it:**

| Frontmatter | You (`/name`) | Claude on its own | Description in context |
| --- | --- | --- | --- |
| (default) | Yes | Yes | Yes |
| `disable-model-invocation: true` | Yes | No | No |
| `user-invocable: false` | No | Yes | Yes |

  Use `disable-model-invocation: true` for anything with side effects (creating files, deploying, committing): you decide when it runs. Use `user-invocable: false` for background knowledge that is not a command.
- **Arguments:** `$ARGUMENTS` in the text is replaced by whatever follows the command, so `/new-lab 05-mcp` passes `05-mcp`.
- **Dynamic context:** a line `` !`command` `` runs before Claude reads the skill, and Claude sees the command's output in its place. The skill then starts from current facts (the root pom, a diff, a file list) instead of what Claude guesses.
- **Tools:** `allowed-tools` pre-approves tools while the skill runs; `disallowed-tools` blocks some. A skill in a repository can grant itself tools, so read the frontmatter of skills in repositories you clone, as you would their hooks.
- **Once loaded, it stays:** the skill's text enters the conversation once and stays for the rest of the session. Write standing instructions, not "first do X" steps that stop making sense later.

### Subagents

A subagent is a Markdown file in `.claude/agents/` (or `~/.claude/agents/`) whose frontmatter names it and whose body is its system prompt.

- **Fresh context:** it starts with its own system prompt, `CLAUDE.md` and the task Claude hands it. It does not see your conversation. It returns one result, and only that result enters your session. The noise of its work (files read, commands run) stays out of your context.
- **Its own limits:** `tools` lists what it may use; anything left out is not available, enforced by Claude Code. `model`, `maxTurns`, `permissionMode` and `isolation: worktree` (its own copy of the repository) are also per subagent.
- **When Claude uses it:** Claude delegates when your request matches the subagent's `description`, or when you name it ("use the convention-reviewer subagent to ...").
- **When it appears:** Claude Code watches `.claude/agents/` for changes, but if the folder did not exist when the session started, a new agent file may not be picked up and Claude falls back to a general-purpose agent. Check with `/agents`; if yours is missing, start a new session.
- **Built-in ones:** `Explore` (read-only search) and `Plan` start without `CLAUDE.md` to stay small; the general-purpose agent has every tool.

### Which one?

| You have | Put it in |
| --- | --- |
| A fact or convention that applies to most work in the repo | `CLAUDE.md` |
| A procedure you repeat, with steps and maybe fresh inputs | Skill (with `disable-model-invocation` if it changes things) |
| Knowledge needed only for some tasks | Skill that Claude invokes (default), or a path-scoped rule |
| A task that should be done independently, with restricted tools, returning a summary | Subagent |
| Something that must never happen | Permission rule or hook (Lesson 3) |

A skill and a subagent can work together: `context: fork` runs a skill's text as the task of a subagent, and a subagent's `skills` field preloads skills into it.

### Verify the output, not the vibe

A skill that "looks right" can still forget one step on a Friday afternoon. In the lab, the skill ends by running a check script, and you trust the script's PASS lines, not the agent's summary. This is the same idea as the hook in Lesson 3: put the judgment in code where you can.

## Lab

Follow `labs/04-skills-and-subagents/README.md`:

1. Write a `/new-lab` skill that scaffolds a lab module, run it, and check the result with `check-new-lab.sh`.
2. Write a read-only `convention-reviewer` subagent and run it on a sample class that breaks five conventions.
3. Compare what each mechanism costs and what it can do.

## Verify

- `check-new-lab.sh 99-demo` prints only PASS lines after `/new-lab 99-demo`.
- `/context` shows no cost for `new-lab` before you run it.
- The reviewer reports all five findings in the sample, edits nothing, and its report follows the format you set.

## Common mistakes

- Expecting the reviewer to be stricter than the rules. A reviewer that checks against `CLAUDE.md` is only as precise as `CLAUDE.md`. "Configuration objects are records" let a constructor with two loose parameters pass, the same miss as run B in Lesson 2; the rule had to say "never as loose constructor parameters" before the reviewer flagged it.
- Trusting a new subagent before `/agents` lists it. If it is not listed, your request runs on a general-purpose agent with every tool, which is exactly what the restricted subagent was meant to avoid.
- Leaving empty folders to git. A scaffold that creates `src/main/java/...` with no file inside disappears on the next clone; put a `.gitkeep` in it.
- A vague description. "Helps with labs" fires at the wrong times or never. Say what it does and when: "Scaffolds a new lab Maven module ... Use when adding a lab."
- Copying the rules into the reviewer's prompt. Point it at `CLAUDE.md` instead; two copies drift apart.
- Giving a reviewer write tools "just in case". A reviewer that can fix things will, and you lose the separation between finding and fixing.
- Forgetting that a subagent does not see your conversation. Everything it needs must be in its prompt or in the task Claude hands it.
- Steps that only make sense once. Skill text stays in context for the whole session; "now delete the file" can be followed again later.

## Example results

The first learner's run (Claude Code 2.1.228):

- `/new-lab 99-demo`: all 10 checks passed on the first run.
- `convention-reviewer` on the sample: the first run missed the loose-parameter constructor. After the config rule in `CLAUDE.md` was made explicit, it reported all five problems (seven lines, with Javadoc split per member) and edited nothing.
- A session opened before `.claude/agents/` existed did not see the new subagent and delegated to a general-purpose agent instead.

## Summary

- `CLAUDE.md` for what always applies; skills for procedures and occasional knowledge; subagents for independent work with its own tools and a clean context.
- A skill's description decides when it loads; `disable-model-invocation` keeps side effects under your control.
- A subagent's `tools` list is enforced; its report format is the contract with your session.

## Homework

Write a second skill, `/new-lesson`, that starts a lesson the way `CLAUDE.md` describes (copy the template, update the syllabus, add glossary terms). Decide: should Claude be allowed to invoke it on its own? Then give the `convention-reviewer` a `maxTurns` limit and find the smallest value at which it still reports all five findings.

## Resources

- [Skills](https://code.claude.com/docs/en/skills)
- [Subagents](https://code.claude.com/docs/en/sub-agents)
- [Agent Skills specification](https://agentskills.io)

<!-- Instructor notes: the first learner already had procedures repeated by hand in this repo (adding lab modules); use that as the motivating example. -->
