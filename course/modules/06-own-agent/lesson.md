---
id: 6
slug: own-agent
title: Building your own agent
module: 6
duration_min: 120
prerequisites: [Lesson 3, Lesson 5]
outcomes:
  - Explain the agentic loop as code: request, tool calls, tool results, stop reason
  - Read and change a working Java agent built on the official Anthropic SDK
  - Add a tool with a clear definition, safe input handling and useful results
  - Test an agent without calling the model, using a scripted test double
  - Point out where a harness such as Claude Code adds permissions, limits and context management to the same loop
tested_with:
  claude_code: "2.1.228"
  java: "21"
  anthropic_java: "3.27.0"
  model: "claude-opus-5-6"
lab: labs/06-own-agent
status: review
---

# Lesson 6: Building your own agent

## Why it matters

In Lessons 2 to 5 you configured a [harness](../../glossary.md) someone else wrote. Every rule you added (a permission, a hook, an MCP tool) plugged into one loop that you never saw. In this lesson you read that loop in about 100 lines of Java, run it against the real model, and give it a new tool. After that, a harness is no longer a black box: you know which part of it each setting changes.

## Concept

### The loop

An [agentic loop](../../glossary.md) is a conversation with the model in which your program plays the user's side:

```
messages = [ user: task ]
repeat:
    reply = model(system, tools, messages)
    messages += reply                      # the whole reply, tool calls included
    if reply.stop_reason != "tool_use": return reply.text
    results = run every tool call in reply
    messages += user: results              # all results in ONE message
```

Three facts carry the whole design:

1. **The model never runs anything.** It only writes a [tool_use block](../../glossary.md): a tool name and JSON arguments. Your code decides whether to run it, runs it, and sends back a `tool_result` with the same id.
2. **The model has no memory between calls.** Each request carries the full history. That is why the history grows each turn, why long sessions get expensive, and why Claude Code compacts.
3. **The [stop reason](../../glossary.md) says what happens next.** `tool_use` means "run these and call me again". `end_turn` means "I'm done". `max_tokens` means the reply was cut off. `pause_turn` means "send it back unchanged and I'll go on".

### When and where a tool runs

A common surprise: the model does not filter anything up front, and it does not see your code. Follow one question through the lab agent:

| Step | Where | What happens |
| --- | --- | --- |
| 1 | Your program | Sends the task, the system prompt and the tool **definitions** (name, description, schema). No file content, no code. |
| 2 | Model | Reads the descriptions and decides: "`search_files` for `currentTimeMillis` will find this fastest." It replies with a `tool_use` block and stops (`stop_reason: tool_use`). |
| 3 | Your program | Looks up `search_files` in its map, checks the path, runs the Java method **on your machine**, and gets text back. |
| 4 | Your program | Sends the whole history again, plus a `tool_result` with that text. |
| 5 | Model | Reads the result for the first time. Either asks for another tool (back to step 3) or writes the answer (`end_turn`). |

So the tool is your code, running in your process, with your file access. The model only ever sees two things about it: its definition before the call, and its result after. That is why a vague description makes the model pick the wrong tool, and why a tool that is never in the list cannot be used, however good its code is.

### Where a harness adds value

Map Claude Code's features onto the loop and each one is a few lines in a known place:

| Claude Code feature | Where it sits in the loop |
| --- | --- |
| Permission rules, permission prompt | Before running a tool call |
| PreToolUse / PostToolUse hooks | Just before and just after running a tool call |
| Stop hook | Where the loop would return; it can push one more turn |
| CLAUDE.md, skills | Text added to `system` or to `messages` |
| MCP | More entries in the tool list, run by another process |
| Subagent | A second loop with its own history, whose final text becomes one tool result |
| Compaction | Rewriting `messages` when it gets too long |
| Max turns (`--max-turns`) | The loop's upper bound |

The lab agent has three of them: a tool list, an approval check for tools that change something, and a turn limit.

### Tools are an interface for a model

A tool definition is the only documentation the model gets. Write it for a reader that is smart but has never seen your code:

- **Name and description** say what the tool does and when to use it.
- **Input schema** lists the arguments, with a description each.
- **Results** are text the model will read. Say what happened: "No matches." beats an empty string, which the model reads as an error. (Lesson 5 showed the same with `PASS`.)
- **Input is untrusted.** Arguments come from a model that may have read a prompt injection a minute ago. The lab's `Workspace.resolve` refuses `../` and absolute paths for every tool, in one place.

### Testing without the model

A model call is slow, costs money and gives a different answer each time. The loop itself is deterministic, so the lab hides the API behind a one-method interface, `ModelClient`, and the tests swap in a [test double](../../glossary.md) that replays prepared replies. That covers the parts that break: the history, ids that match, refusals, the turn limit. The real model is for the last step: does the agent do something useful?

## Lab

The lab is in [labs/06-own-agent](../../../labs/06-own-agent/README.md):

1. Read `Agent.java` and run the tests. Change one line, watch a test fail, change it back.
2. Finish `SearchFilesTool` until its tests pass, then **register it in `Main`**: a tool the agent does not offer to the model does not exist for the model.
3. Sign in, run the agent on a real question, and read its log.
4. Bonus: add a tool that changes something and see the approval prompt.

## Verify

- `mvn -q verify` passes with `SearchFilesToolTest` enabled.
- A live run prints one `[agent] turn N` line per model call and ends with `stop_reason=end_turn`.
- For the question in part 3, the log shows `search_files` calls and the answer names real files.

### Example results

One run of the part 3 question ("Which classes in this repo call `System.currentTimeMillis`, and which lab is each in?"), same answer both times:

| Tools offered | Turns | Input tokens per turn | Input tokens total |
| --- | --- | --- | --- |
| `list_files`, `read_file` | 4 | 564 / 2,630 / 18,119 / 20,057 | 41,370 |
| plus `search_files` | 3 | 728 / 3,815 / 5,174 | 9,717 |

Without search the model listed the files and read them, and every file it read stayed in the history and was sent again on each later turn: input tokens grow with everything read so far. One well-made tool cut input tokens by more than three quarters. The whole lab cost about $0.20 in API credit.

## Common mistakes

- **Adding only the text of the reply to the history.** The next request then has a `tool_result` without its `tool_use`, and the API rejects it. Add the whole reply.
- **One message per tool result.** When the model asks for several tools at once, send all results in one user message. Splitting them teaches the model to stop calling tools in parallel.
- **Dropping a failed call.** Every `tool_use` needs a `tool_result`. A failure is a result with `is_error: true` and a message the model can act on.
- **No turn limit.** A model that keeps asking for tools runs up your bill. The limit is cheap insurance, like the Stop hook's counter in Lesson 3.
- **Trusting tool input.** Validate paths and arguments in the tool, not in the prompt.
- **Writing a tool and not registering it.** The tests pass, the agent never uses it. The model only knows the tools in the request.

## Summary

- An agent is a loop: send history and tools, run what the model asks for, send results back, stop when the stop reason says so.
- Everything a harness adds (permissions, hooks, context, subagents) sits at a known point in that loop.
- Tools are an interface for a model: clear definitions, safe input handling, results that say what happened. Test the loop with a scripted model.

## Homework

Pick one Claude Code feature from the table above and add a small version of it to the lab agent. Two suggestions: a `PostToolUse`-style check that runs after every tool and can add a note to the result, or a log file with one JSON line per turn (tokens in and out) so you can see what each turn costs. Write a test with the scripted model first. Lesson 7 uses the agent in a CI-style workflow.

## Resources

- [Tool use overview](https://platform.claude.com/docs/en/agents-and-tools/tool-use/overview)
- [Handling stop reasons](https://platform.claude.com/docs/en/build-with-claude/handling-stop-reasons)
- [Anthropic Java SDK](https://github.com/anthropics/anthropic-sdk-java)
- [Claude Agent SDK](https://code.claude.com/docs/en/agent-sdk): Claude Code's own harness as a library, for when you want its built-in tools rather than your own loop

<!-- Instructor notes: the SDK also has a tool runner (beta) that writes the loop for you. We write it by hand on purpose: the point is to see it. Mention the runner at the end. -->
