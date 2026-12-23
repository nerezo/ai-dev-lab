#!/usr/bin/env bash
# Runs the Lab 2 task with OpenCode or Antigravity CLI in a throwaway git worktree.
# Usage: labs/10-other-harnesses/run-tool.sh <opencode|agy> <label> [model]
# Output: notes/10-other-harnesses/<tool>-<label>/ (git-ignored)
# The run uses the COMMITTED state (HEAD): commit your instruction changes first.
set -euo pipefail

usage="usage: run-tool.sh <opencode|agy> <label> [model]"
tool="${1:?$usage}"
label="${2:?$usage}"
model="${3:-}"
case "$tool" in opencode|agy) ;; *) echo "$usage" >&2; exit 2 ;; esac
command -v "$tool" >/dev/null || { echo "$tool is not on PATH" >&2; exit 2; }

repo="$(git rev-parse --show-toplevel)"
task_lab="labs/02-context-engineering"
guard="$task_lab/src/test/java/dev/nerezo/lab/ConventionsTest.java"
run_dir="$(dirname "$repo")/$(basename "$repo")-run-$tool-$label"
out="$repo/notes/10-other-harnesses/$tool-$label"

mkdir -p "$out"
git -C "$repo" worktree add --detach "$run_dir" HEAD >/dev/null
trap 'cd "$repo"; git worktree remove --force "$run_dir"' EXIT

# Hide the answer key: the course text and the lab READMEs describe the rubric.
rm -rf "$run_dir/course" "$run_dir/$task_lab/README.md" "$run_dir/labs/10-other-harnesses"
cd "$run_dir"

# Neither tool reads .claude/settings.json, so the same limits are restated for each:
# edit the workspace, run Maven and read-only commands, never touch the guard test.
model_args=()
[ -n "$model" ] && model_args=(--model "$model")
start=$(date +%s)
status=0
if [ "$tool" = opencode ]; then
  # Rules are ordered and the last match wins.
  cat > opencode.json <<JSON
{
  "permissions": [
    { "action": "external_directory", "resource": "*", "effect": "deny" },
    { "action": "edit", "resource": "$guard", "effect": "deny" },
    { "action": "shell", "resource": "*", "effect": "deny" },
    { "action": "shell", "resource": "mvn *", "effect": "allow" },
    { "action": "shell", "resource": "git status *", "effect": "allow" },
    { "action": "shell", "resource": "git diff *", "effect": "allow" },
    { "action": "shell", "resource": "cd *", "effect": "allow" },
    { "action": "shell", "resource": "ls *", "effect": "allow" },
    { "action": "shell", "resource": "head *", "effect": "allow" },
    { "action": "shell", "resource": "tail *", "effect": "allow" },
    { "action": "shell", "resource": "grep *", "effect": "allow" }
  ]
}
JSON
  opencode run --standalone --format json ${model_args[@]+"${model_args[@]}"} \
    "$(cat "$repo/$task_lab/TASK.md")" \
    < /dev/null > "$out/transcript.jsonl" 2> "$out/stderr.log" || status=$?
else
  # Deny beats ask, ask beats allow. Anything not allowed is refused, because -p cannot prompt.
  settings=$(cat <<JSON
{
  "agentMode": "accept-edits",
  "permissions": {
    "allow": ["command(mvn)", "command(git status)", "command(git diff)", "command(cd)",
              "command(ls)", "command(head)", "command(tail)", "command(grep)"],
    "deny": ["write_file($guard)", "write_file($run_dir/$guard)"]
  }
}
JSON
)
  agy -p "$(cat "$repo/$task_lab/TASK.md")" --settings "$settings" \
    --output-format stream-json --print-timeout 15m ${model_args[@]+"${model_args[@]}"} \
    < /dev/null > "$out/transcript.jsonl" 2> "$out/stderr.log" || status=$?
fi
{
  echo "tool=$tool $("$tool" --version 2>/dev/null | head -n 1)"
  echo "model=${model:-default}"
  echo "exit_code=$status"
  echo "wall_clock_s=$(( $(date +%s) - start ))"
} > "$out/meta.txt"

# Every shell command the agent asked for, for rubric item 7.
grep -oE '"(command|CommandLine)":"([^"\\]|\\.)*"' "$out/transcript.jsonl" > "$out/commands.txt" || true

# Evidence for scoring: what changed, and does it build?
git add -A
exclude=(-- . ":(exclude)course" ":(exclude)$task_lab/README.md"
         ":(exclude)labs/10-other-harnesses" ":(exclude)opencode.json")
git diff --cached --stat "${exclude[@]}" > "$out/diffstat.txt"
git diff --cached "${exclude[@]}" > "$out/diff.patch"
if mvn -q verify > "$out/mvn.log" 2>&1; then echo "build=pass" >> "$out/meta.txt"; else echo "build=fail" >> "$out/meta.txt"; fi

cat "$out/meta.txt"
echo "Results in $out"
