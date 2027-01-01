# Glossary

| Term | Meaning |
| --- | --- |
| ADR (architecture decision record) | A short document that records one design decision: its context, the options considered, the decision, and what it gives up. Kept in the repository next to the code. |
| Agentic loop | The loop in which a model calls a tool, reads the result, and repeats until it reaches its goal. |
| Auto-memory | Notes Claude writes for itself between sessions, stored per project under `~/.claude/projects/<project>/memory/`. |
| Back-of-the-envelope estimate | A quick calculation with round numbers (requests per second, bytes per item) to check whether a design is in the right order of magnitude. |
| Baseline | The measured result of the current setup, kept to compare later changes against. |
| CI (continuous integration) | A service that builds and tests the shared code on every change, on a fresh machine, so a broken change is seen before it is merged. GitHub Actions is one. |
| Context engineering | Choosing what text enters the agent's context, at which moment, so it has the facts it needs and little noise. |
| Context window | The total amount of text (tokens) a model can see at once. |
| Dynamic context injection | A `` !`command` `` line in a skill that Claude Code runs before Claude reads the skill, replacing the line with the command's output. |
| Eval | A repeatable test of a whole agent setup: a fixed task and environment, several runs, a grader and a summary. |
| Fitness function | A test that checks the structure of the code (naming, dependencies, design rules) rather than its behavior. |
| GitHub Actions | GitHub's CI service. A workflow file in `.github/workflows/` says when to run (`on:`) and what to run (`jobs:` and `steps:`). |
| Grader | The part of an eval that scores a run. Code where possible (grep, build), a model or a person where not. |
| Harness | Everything around the model: instructions, tools, permissions, hooks, subagents, evaluation. |
| Headless mode | Running Claude Code non-interactively with `claude -p`, for scripts, CI and repeatable experiments. |
| Hook | A command that runs automatically at a specific point in the agent's lifecycle (e.g. before a tool call). |
| JSON-RPC | A small request/response protocol over JSON: each request has a method, params and an id; each reply has a result or an error with the same id. MCP is built on it. |
| Matcher | The part of a hook configuration that selects which events it runs for, usually by tool name (e.g. `Write\|Edit`). |
| MCP | Model Context Protocol: the standard protocol for connecting external tools and data to agents. A server lists tools; the client (Claude Code) calls them. |
| OpenTelemetry | An open standard for exporting metrics, logs and traces. Claude Code can export its usage through it (`CLAUDE_CODE_ENABLE_TELEMETRY=1`). |
| Pass rate | The share of an eval's runs in which a rule was met, such as 2/3. More telling than the mean score for one rule. |
| Permission denial | A tool call the harness refused. Headless runs list them in the result event under `permission_denials`. |
| Permission mode | The baseline for tool calls that no permission rule covers: default, acceptEdits, plan, auto, dontAsk or bypassPermissions. |
| Permission rule | An allow, ask or deny entry for a tool and pattern, such as `Bash(mvn *)` or `Read(./.env)`. Deny is checked first. |
| Port and adapter | A design split in which the core logic depends on an interface (the port) and each technology, such as a database, is a separate class that implements it (an adapter). |
| Prompt injection | Instructions hidden in content the agent reads (a web page, an issue, a tool result) that try to make it do something its user did not ask for. |
| Protected path | A path, such as the project's `.claude/` folder, whose writes Claude Code prompts for even when an allow rule matches. |
| Regression | A change that makes results worse than before. An eval compares against a baseline to catch it. |
| Secret | A value such as an API key stored encrypted in the CI service and handed to a job at run time, so it never appears in the repository or in logs. |
| Skill | A folder with a `SKILL.md` (frontmatter plus instructions) that Claude loads on demand: by `/name` or when a request matches its description. |
| Stdio transport | An MCP connection where the client starts the server as a local process and exchanges one JSON message per line over its stdin and stdout. |
| Stop reason | The field in a model reply that says why it stopped: `tool_use` (run tools and call again), `end_turn` (done), `max_tokens` (cut off), `pause_turn` (send it back to continue). |
| Subagent | A separate agent with its own system prompt, tools and empty context, defined in `.claude/agents/`, that returns only its result to the main session. |
| Sycophancy | A model's tendency to agree with the user's stated opinion, even when it had good reasons to disagree. |
| Test double | An object that stands in for a real dependency in tests, such as a scripted model that replays prepared replies instead of calling the API. |
| tool_use block | The part of a model reply that asks your code to run a tool: an id, a tool name and JSON arguments. Your code answers it with a `tool_result` block carrying the same id. |
| Worktree | A second working copy of the same git repository, checked out in another folder (`git worktree add`). |
