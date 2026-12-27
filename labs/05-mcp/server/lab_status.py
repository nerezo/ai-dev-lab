#!/usr/bin/env python3
"""A minimal MCP server over stdio, using only the Python standard library.

It speaks JSON-RPC 2.0, one JSON message per line on stdin/stdout:
  initialize  -> who we are and what we support
  tools/list  -> the tools we offer, each with a JSON Schema for its input
  tools/call  -> run one tool and return its result as text

Anything written to stdout must be protocol messages. Log to stderr.
"""
import json
import os
import re
import subprocess
import sys
from pathlib import Path

PROJECT = Path(os.environ.get("CLAUDE_PROJECT_DIR", ".")).resolve()
LAB_NAME = re.compile(r"^[0-9]{2}-[a-z0-9]+(-[a-z0-9]+)*$")

TOOLS = [
    {
        "name": "list_labs",
        "description": "Lists the lab folders under labs/, with each lab's README title "
                       "and whether it is a Maven module in the root pom.",
        "inputSchema": {"type": "object", "properties": {}},
        "annotations": {"readOnlyHint": True},
    },
    {
        "name": "run_lab_tests",
        "description": "Runs the tests of one lab module with Maven and returns the summary.",
        "inputSchema": {
            "type": "object",
            "properties": {"lab": {"type": "string", "description": "Lab folder name, e.g. 02-context-engineering"}},
            "required": ["lab"],
        },
    },
]


def list_labs(_args):
    root_pom = (PROJECT / "pom.xml").read_text()
    lines = []
    for lab in sorted(p for p in (PROJECT / "labs").iterdir() if p.is_dir()):
        readme = lab / "README.md"
        title = readme.read_text().splitlines()[0].lstrip("# ").strip() if readme.exists() else "(no README)"
        module = f"<module>labs/{lab.name}</module>" in root_pom
        lines.append(f"{lab.name} | {title} | {'maven module' if module else 'no module'}")
    return "\n".join(lines)


def run_lab_tests(args):
    # TODO (you): implement this tool. Hints:
    # 1. Read the lab name from args["lab"]. Reject it unless LAB_NAME matches it and
    #    labs/<lab>/pom.xml exists: the name comes from the model, so treat it as untrusted input.
    # 2. Run Maven for that one module, from PROJECT:
    #      subprocess.run(["mvn", "-q", "-pl", f"labs/{lab}", "test"], cwd=PROJECT,
    #                     capture_output=True, text=True, timeout=300)
    # 3. Return "PASS" when the return code is 0, otherwise "FAIL" plus the last ~30 lines of output.
    raise NotImplementedError("run_lab_tests is not implemented yet")


HANDLERS = {"list_labs": list_labs, "run_lab_tests": run_lab_tests}


def handle(msg):
    method, params = msg.get("method"), msg.get("params") or {}
    if method == "initialize":
        return {
            "protocolVersion": params.get("protocolVersion", "2025-06-18"),
            "capabilities": {"tools": {}},
            "serverInfo": {"name": "lab-status", "version": "0.1.0"},
        }
    if method == "tools/list":
        return {"tools": TOOLS}
    if method == "tools/call":
        name = params.get("name")
        if name not in HANDLERS:
            raise ValueError(f"unknown tool: {name}")
        try:
            text, is_error = HANDLERS[name](params.get("arguments") or {}), False
        except Exception as e:  # a tool failure is a result the model can read, not a protocol error
            text, is_error = f"{type(e).__name__}: {e}", True
        return {"content": [{"type": "text", "text": text}], "isError": is_error}
    if method == "ping":
        return {}
    raise LookupError(method)


def main():
    for line in sys.stdin:
        if not line.strip():
            continue
        msg = json.loads(line)
        if "id" not in msg:  # a notification, such as notifications/initialized: no reply
            continue
        try:
            reply = {"jsonrpc": "2.0", "id": msg["id"], "result": handle(msg)}
        except LookupError as e:
            reply = {"jsonrpc": "2.0", "id": msg["id"], "error": {"code": -32601, "message": f"method not found: {e}"}}
        except Exception as e:
            reply = {"jsonrpc": "2.0", "id": msg["id"], "error": {"code": -32602, "message": str(e)}}
        print(json.dumps(reply), flush=True)


if __name__ == "__main__":
    main()
