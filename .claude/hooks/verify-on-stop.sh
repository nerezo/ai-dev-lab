#!/usr/bin/env bash
# Stop hook: do not let the agent finish while the build is red.
#
# Input:  hook event JSON on stdin (session_id, ...).
# Output: exit 0 = stop allowed (build passed, or the retry budget ran out)
#         exit 2 = stop blocked; mvn's own failure output goes to stderr, shown to the agent
#
# Retries up to $max Stop attempts per session, then gives up and hands off to a human via
# systemMessage so a red build can't trap the agent forever.
set -uo pipefail

project="${CLAUDE_PROJECT_DIR:-$(pwd)}"

input="$(cat)"
session="$(jq -r '.session_id // empty' <<<"$input" 2>/dev/null)"
session="${session:-no-session}"
counter="${TMPDIR:-/tmp}/verify-on-stop-$session"
max=3

cd "$project" || exit 1
if out="$(mvn -q verify 2>&1)"; then
  printf 'BUILD SUCCESS!\n'
  rm -f "$counter"
  exit 0
fi

count="$(cat "$counter" 2>/dev/null || echo 0)"
count=$((count + 1))
echo "$count" > "$counter"

if (( count <= max )); then
  echo "$out" | tail -n 30 >&2
  exit 2
fi

rm -f "$counter"
printf '{"systemMessage": "verify still red, a human must look"}'
exit 0
