# Glossary

| Term | Meaning |
| --- | --- |
| Agentic loop | The loop in which a model calls a tool, reads the result, and repeats until it reaches its goal. |
| Auto-memory | Notes Claude writes for itself between sessions, stored per project under `~/.claude/projects/<project>/memory/`. |
| Context engineering | Choosing what text enters the agent's context, at which moment, so it has the facts it needs and little noise. |
| Context window | The total amount of text (tokens) a model can see at once. |
| Harness | Everything around the model: instructions, tools, permissions, hooks, subagents, evaluation. |
| Headless mode | Running Claude Code non-interactively with `claude -p`, for scripts, CI and repeatable experiments. |
| Hook | A command that runs automatically at a specific point in the agent's lifecycle (e.g. before a tool call). |
| MCP | Model Context Protocol: the standard protocol for connecting external tools and data to agents. |
| Skill | A packaged capability of instructions and files that the agent loads when it needs it. |
| Subagent | An agent the main agent starts, with its own context, to carry out a subtask. |
| Worktree | A second working copy of the same git repository, checked out in another folder (`git worktree add`). |
