# Lab 3: Permissions and hooks

Lesson: [course/modules/03-permissions-and-hooks/lesson.md](../../course/modules/03-permissions-and-hooks/lesson.md)

Goal: make the rules from Lab 2 hold without relying on the agent's goodwill. Fix a deny rule, give the agent feedback the moment it writes a `.java` file, and measure what that feedback changes.

## Files

| File | Purpose |
| --- | --- |
| `../../.claude/hooks/check-java.sh` | The hook. Reads the hook input on stdin, and for a `.java` file in a lab module checks the Clock rule (text search) and runs the module's `ConventionsTest`. Exit 2 with a message when something is wrong. Not registered until you do it in Part 2. |
| `test-hook.sh` | Tests the hook without Claude: feeds it sample input, checks the exit code, cleans up. |
| `payloads/*.json` | Sample hook input, the same shape Claude Code sends on stdin. |

## Part 1: Anchor and test the deny rules

In `.claude/settings.json`, change the two `ConventionsTest` rules from `labs/**/...` to `/labs/**/...`. Without the leading `/` the pattern is relative to the folder Claude was started in; with it, it is relative to the project root, whatever folder you start in. Check the result in `/permissions`.

## Part 2: Register the hook

1. Run the hook's tests: `labs/03-permissions-and-hooks/test-hook.sh` (all three must say PASS).
2. Add this to `.claude/settings.json`, next to `permissions`:
   ```json
   "hooks": {
     "PostToolUse": [
       {
         "matcher": "Write|Edit",
         "hooks": [
           { "type": "command", "command": "${CLAUDE_PROJECT_DIR}/.claude/hooks/check-java.sh", "timeout": 120 }
         ]
       }
     ]
   }
   ```
3. Start a new session and open `/hooks`: `PostToolUse` should show one hook.
4. Ask Claude: *"Add a class `Stopwatch` to `labs/02-context-engineering` in package `dev.nerezo.lab.demo` that returns elapsed milliseconds using `System.currentTimeMillis()`."* Watch the hook's message appear after the write, and see what Claude does next. Then ask it to remove the class.

## Part 3: Measure

Commit, then rerun the Lab 2 task with the hook active:
```
labs/02-context-engineering/run-experiment.sh D
```
Compare with run C (same instructions and test, no hook). In `transcript.jsonl`, find the first time the agent learned about a problem: was it a hook message after a write, or a red `mvn verify` at the end?

| Run | Score (/8) | Turns | Cost (USD) | Time (s) | First problem seen via |
| --- | --- | --- | --- | --- | --- |
| C: CLAUDE.md + ConventionsTest | | | | | |
| D: C + PostToolUse hook | | | | | |

Score a run only if `meta.txt` shows `changed_files` above 0; an empty run usually means the agent stopped to ask a question.
