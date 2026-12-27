#!/usr/bin/env bash
# Talks to the lab-status MCP server the way Claude Code does, without Claude.
# Usage: labs/05-mcp/test-server.sh
set -uo pipefail
repo="$(git rev-parse --show-toplevel)"
server="$repo/labs/05-mcp/server/lab_status.py"
fails=0

replies="$(CLAUDE_PROJECT_DIR="$repo" python3 "$server" <<'JSON'
{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"test","version":"0"}}}
{"jsonrpc":"2.0","method":"notifications/initialized"}
{"jsonrpc":"2.0","id":2,"method":"tools/list"}
{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"list_labs","arguments":{}}}
{"jsonrpc":"2.0","id":4,"method":"tools/call","params":{"name":"run_lab_tests","arguments":{"lab":"02-context-engineering"}}}
{"jsonrpc":"2.0","id":5,"method":"tools/call","params":{"name":"run_lab_tests","arguments":{"lab":"../../etc"}}}
JSON
)"

reply() { python3 -c 'import json,sys; [print(json.dumps(m)) for m in map(json.loads, sys.stdin) if m.get("id")==int(sys.argv[1])]' "$1" <<<"$replies"; }
text()  { reply "$1" | python3 -c 'import json,sys; r=json.load(sys.stdin)["result"]; print(("ERROR " if r.get("isError") else "") + r["content"][0]["text"])'; }
check() { if eval "$2"; then echo "PASS $1"; else echo "FAIL $1"; fails=$((fails + 1)); fi; }

check "initialize names the server"           '[[ "$(reply 1)" == *"lab-status"* ]]'
check "tools/list offers both tools"          '[[ "$(reply 2)" == *list_labs* && "$(reply 2)" == *run_lab_tests* ]]'
check "list_labs lists lab 02 as a module"    '[[ "$(text 3)" == *"02-context-engineering"*"maven module"* ]]'
check "run_lab_tests runs lab 02 and passes"  '[[ "$(text 4)" == PASS* ]]'
check "run_lab_tests rejects a path"          '[[ "$(text 5)" == ERROR* ]]'
check "only protocol messages on stdout"      '[[ "$(wc -l <<<"$replies" | tr -d " ")" == 5 ]]'

echo "--- list_labs said:"; text 3
echo "--- run_lab_tests said:"; text 4 | head -5
(( fails == 0 )) && echo "All checks passed" || { echo "$fails check(s) failed"; exit 1; }
