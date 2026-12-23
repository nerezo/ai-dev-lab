#!/usr/bin/env bash
# Runs TASK.md headlessly in a throwaway git worktree and records the result.
# Usage: labs/02-context-engineering/run-experiment.sh <label>
# Output: notes/02-context-engineering/<label>/ (git-ignored)
# The run uses the COMMITTED state (HEAD): commit your CLAUDE.md changes first.
# Your personal instructions (~/.claude/CLAUDE.md and ~/.claude/rules/) are
# excluded, so only the repository's harness is measured. Project CLAUDE.md,
# project settings and project hooks still load.
set -euo pipefail

label="${1:?usage: run-experiment.sh <label>}"
repo="$(git rev-parse --show-toplevel)"
lab="labs/02-context-engineering"
run_dir="$(dirname "$repo")/$(basename "$repo")-run-$label"
out="$repo/notes/02-context-engineering/$label"
claude_bin="${CLAUDE_BIN:-claude}"
user_dir="${CLAUDE_CONFIG_DIR:-$HOME/.claude}"
isolate="{\"claudeMdExcludes\":[\"$user_dir/CLAUDE.md\",\"$user_dir/rules/**\"]}"

mkdir -p "$out"
git -C "$repo" worktree add --detach "$run_dir" HEAD >/dev/null

# Hide the answer key: the course text and the lab README describe the rubric.
rm -rf "$run_dir/course" "$run_dir/$lab/README.md"

cd "$run_dir"
start=$(date +%s)
CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 "$claude_bin" -p "$(cat "$repo/$lab/TASK.md")" \
  --settings "$isolate" \
  --output-format stream-json --verbose \
  --allowedTools "Read,Edit,Write,Bash(mvn *),Bash(git status),Bash(git diff *)" \
  > "$out/transcript.jsonl" || true
# Last event is the run summary (num_turns, total_cost_usd, result text).
grep '"type":"result"' "$out/transcript.jsonl" | tail -n 1 > "$out/claude.json" || true
# Every shell command the agent ran, for rubric item 7.
grep -o '"command":"[^"]*"' "$out/transcript.jsonl" > "$out/commands.txt" || true
echo "wall_clock_s=$(( $(date +%s) - start ))" > "$out/meta.txt"

# Evidence for scoring: what changed, and does it build?
# Exclude the answer key we deleted ourselves, so only the agent's changes show.
git add -A
exclude=(-- . ":(exclude)course" ":(exclude)$lab/README.md")
git diff --cached --stat "${exclude[@]}" > "$out/diffstat.txt"
git diff --cached "${exclude[@]}" > "$out/diff.patch"
echo "changed_files=$(git diff --cached --name-only "${exclude[@]}" | wc -l | tr -d ' ')" >> "$out/meta.txt"
if mvn -q verify > "$out/mvn.log" 2>&1; then echo "build=pass" >> "$out/meta.txt"; else echo "build=fail" >> "$out/meta.txt"; fi

cd "$repo"
git worktree remove --force "$run_dir"
echo "Results in $out"
