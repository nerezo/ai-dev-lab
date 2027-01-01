#!/usr/bin/env python3
"""Shows what an agent did in one headless run: every tool call in order, then where the
tokens, money and permission denials went.

Usage: trace.py <run-dir>
  <run-dir> holds transcript.jsonl, written by run-experiment.sh (claude -p --output-format stream-json).
"""
import json
import sys
from pathlib import Path


def short(tool, args):
    """One readable line for a tool call's input."""
    for key in ("command", "file_path", "pattern", "path", "description"):
        if key in args:
            return str(args[key]).replace("\n", " ")[:100]
    return json.dumps(args)[:100]


def main(run_dir):
    """Prints the trace of one run."""
    events = [json.loads(line) for line in (Path(run_dir) / "transcript.jsonl").read_text().splitlines() if line.strip()]
    calls, errors = {}, set()
    for event in events:
        message = event.get("message")
        content = message.get("content", []) if isinstance(message, dict) else []
        if not isinstance(content, list):
            continue
        for block in content:
            if event.get("type") == "assistant" and block.get("type") == "tool_use":
                calls[block["id"]] = (block["name"], short(block["name"], block.get("input", {})))
            elif event.get("type") == "user" and block.get("type") == "tool_result" and block.get("is_error"):
                errors.add(block["tool_use_id"])

    print("Tool calls, in order (! = the tool returned an error or was denied):")
    for n, (call_id, (name, detail)) in enumerate(calls.items(), 1):
        print(f"{n:3} {'!' if call_id in errors else ' '} {name:<6} {detail}")

    result = next((e for e in reversed(events) if e.get("type") == "result"), None)
    if result is None:
        print("\nNo result event: the run did not finish.")
        return
    usage = result.get("usage", {})
    print(f"\nTurns: {result.get('num_turns')}   cost: ${result.get('total_cost_usd', 0):.2f}   "
          f"API time: {result.get('duration_api_ms', 0) / 1000:.0f}s of {result.get('duration_ms', 0) / 1000:.0f}s")
    print(f"Tokens: input {usage.get('input_tokens', 0):,}, cache read {usage.get('cache_read_input_tokens', 0):,}, "
          f"cache write {usage.get('cache_creation_input_tokens', 0):,}, output {usage.get('output_tokens', 0):,}")
    for model, m in result.get("modelUsage", {}).items():
        print(f"  {model}: ${m.get('costUSD', 0):.4f}")
    denials = result.get("permission_denials", [])
    print(f"Permission denials: {len(denials)}")
    for d in denials:
        print(f"  {d.get('tool_name')}: {short(d.get('tool_name'), d.get('tool_input', {}))}")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    main(sys.argv[1])
