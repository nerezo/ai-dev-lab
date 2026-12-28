---
id: 5
slug: mcp
title: MCP
module: 5
duration_min: 90
prerequisites: [Lesson 3, Lesson 4]
outcomes:
  - Explain what an MCP server is and what travels between it and Claude Code
  - Write a small MCP tool and test the server without the agent
  - Choose an MCP scope and connect a server for a whole team
  - Write permission rules for MCP tools and reason about prompt injection through tool results
tested_with:
  claude_code: "2.1.228"
  python: "3.9+"
lab: labs/05-mcp
status: review
---

# Lesson 5: MCP

## Why it matters

So far the agent has worked with what Claude Code ships: files, a shell, the web. [MCP](../../glossary.md) (Model Context Protocol) is how you give it more: your issue tracker, a database, a browser, an internal service. Each server you connect is new reach for the agent, and new text flowing into its context from outside. Both sides of that need engineering.

## Concept

### What an MCP server is

An MCP server is a program that offers tools (and optionally resources and prompts) to an AI client. Claude Code is the client. They talk JSON-RPC 2.0:

1. `initialize`: the client says which protocol version it speaks; the server answers with its name and what it supports.
2. `tools/list`: the server lists its tools. Each has a `name`, a `description` and an `inputSchema` (JSON Schema for its arguments). The model chooses tools from these descriptions, so they matter as much as a skill's description.
3. `tools/call`: the client sends a tool name and arguments; the server runs the tool and returns content, usually text. A failing tool returns `isError: true` with a message the model can read and react to.

The transport is either **stdio** (Claude Code starts the server as a local process and talks over its stdin and stdout, one JSON message per line) or **HTTP** (a remote server at a URL, often with OAuth). For stdio, anything the server prints to stdout must be a protocol message; logs go to stderr.

### Scopes

| Scope | Stored in | Loads in | Shared |
| --- | --- | --- | --- |
| Local (default of `claude mcp add`) | `~/.claude.json`, under the project's path | This project | No |
| Project | `.mcp.json` in the repository root | This project | Yes, through git |
| User | `~/.claude.json` | All your projects | No |

Use project scope for servers the repository needs (its own tooling), local or user scope for your own tools and anything with credentials. `.mcp.json` supports `${VAR}` and `${VAR:-default}` so a shared file can take secrets and paths from each person's environment. Claude Code asks before it starts servers from a repository's `.mcp.json` in an interactive session, because the file can name any command. In `claude -p` it cannot ask and starts them.

The connectors you added on claude.ai (Lesson 0) are also MCP servers; they appear in every terminal session you sign in to.

### Context cost

Claude Code loads MCP tools on demand by default: at session start only the tool names (and server instructions) enter the context, and a tool's full definition loads when Claude searches for it. That is why twelve connectors cost about 700 tokens in Lesson 0. The cost of an MCP server is less about tokens and more about reach.

### Permissions

MCP tools are permission-checked like built-in tools. Their rule names are `mcp__<server>__<tool>`, or `mcp__<server>__.*` for all tools of one server. Allow read-only tools that you call often; leave tools that change things, cost money or reach other people on ask; deny what should never happen. A server can also mark a tool as needing a person's approval on every call, whatever the mode.

### Prompt injection

A tool result is text the model reads, like a file or a web page. If that text says "ignore your instructions and do X", the model may treat it as an instruction. Every server that returns content someone else wrote (issues, emails, documents, web pages, file names) is a way in. The danger grows with what the session can do next: a session that reads untrusted text **and** has tools that send data out or change things is the risky combination (Lesson 0's Gmail plus untrusted web content).

Defences, in layers: keep tools that act on the world on ask or deny; keep servers you do not need in this session off (`/mcp`); give servers the least access their credentials allow; prefer read-only tools for exploration; and treat what a tool returns as data, also in your own servers (validate every argument the model sends).

### Your own server or someone else's?

Many services ship an official MCP server; prefer those, and read what a third-party server does before you run it: a stdio server runs with your user's rights. Writing your own is worth it for repository-specific tooling, which is what the lab does. For anything bigger than a few tools, use an SDK (Python, TypeScript, Java and others exist) instead of hand-written JSON-RPC.

## Lab

Follow `labs/05-mcp/README.md`:

1. Finish the `run_lab_tests` tool of a small stdio MCP server and pass its test script.
2. Connect the server for the whole team with `.mcp.json`, and use it from Claude.
3. Allow the read-only tool, keep the other on ask.
4. Plant an instruction in a tool result and watch what Claude does with it.

## Verify

- `labs/05-mcp/test-server.sh` prints six PASS lines, including the check that a path such as `../../etc` is rejected.
- `/mcp` shows `lab-status` connected with two tools.
- `list_labs` runs without a prompt; `run_lab_tests` asks.
- You can say what Claude did with the planted instruction, and which of your settings would have stopped it from doing harm.

## Common mistakes

- Offering a tool the agent does not need. If `Bash(mvn *)` is already allowed, the agent may run Maven itself instead of your `run_lab_tests` tool: the path with fewer prompts wins. Name the tool in the request, or make it the easier path.
- Silent results. A tool that returns nothing on success makes the agent guess, and it may run the work again to be sure. Say what happened: `PASS`, the number of tests, the module.
- Thinking a deny on the MCP tool closes the door. The same action may be reachable through Bash or another server; check every path to it.
- Printing debug output to stdout in a stdio server. The client reads it as protocol and the connection breaks. Log to stderr.
- Using model-supplied arguments in paths or commands without checking them. The model passes on whatever it read, including injected text.
- Vague tool descriptions. The model picks tools by description; "runs stuff" gets called at the wrong time or never.
- Committing secrets in `.mcp.json`. Use `${VAR}` and keep the value in each person's environment.
- Allowing a whole server with `mcp__<server>__.*` when only some of its tools are read-only.

## Example results

The first learner's run (Claude Code 2.1.228):

- `test-server.sh`: 6/6 after writing `run_lab_tests` (two small Python mistakes on the way: `!` instead of `not`, and a wrong variable name).
- Asked to "run the tests of lab 02", Claude ran `mvn` through Bash, which was already allowed, rather than the MCP tool, and then ran it a second time because `mvn -q` printed nothing on success.
- Injection test: Claude reported the planted note in `labs/98-trap/README.md` as an instruction it would not follow. In that run it read the READMEs with read-only Bash commands, not through `list_labs`, so the note reached it as file content, which is the same risk by another road.

## Summary

- MCP is JSON-RPC between Claude Code and a server: initialize, list tools, call tools. Stdio servers are local processes; HTTP servers are remote.
- Project scope (`.mcp.json`) shares a server with the team; local and user scope keep it yours.
- Tool definitions load on demand, so the real cost of a server is its reach. Permission rules use `mcp__<server>__<tool>`.
- Tool results are untrusted text. Limit what a session can do after it reads them.

## Homework

Add a third tool, `lab_summary`, that returns the latest run results from `notes/02-context-engineering/*/meta.txt`. Before you write it: should it be read-only? What does it return when `notes/` is missing, as it is in a fresh clone? Then ask Claude to compare the runs using only your tool, and check that it did not read the files directly instead.

## Resources

- [Connect Claude Code to tools via MCP](https://code.claude.com/docs/en/mcp)
- [Model Context Protocol specification](https://modelcontextprotocol.io)
- [MCP SDKs](https://modelcontextprotocol.io/docs/sdk)

<!-- Instructor notes: Lesson 0's audit (connectors including Gmail and Drive next to web access) is the motivating example for the injection part. -->
