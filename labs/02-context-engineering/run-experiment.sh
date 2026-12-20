#!/usr/bin/env bash
# Runs TASK.md headlessly in a throwaway git worktree and records the result.
# Usage: labs/02-context-engineering/run-experiment.sh <label>
# Output: notes/02-context-engineering/<label>/ (git-ignored)
# The run uses the COMMITTED state (HEAD): commit your CLAUDE.md changes first.
set -euo pipefail

label="${1:?usage: run-experiment.sh <label>}"
repo="$(git rev-parse --show-toplevel)"
lab="labs/02-context-engineering"
run_dir="$(dirname "$repo")/$(basename "$repo")-run-$label"
out="$repo/notes/02-context-engineering/$label"
claude_bin="${CLAUDE_BIN:-claude}"

mkdir -p "$out"
git -C "$repo" worktree add --detach "$run_dir" HEAD >/dev/null

# Hide the answer key: the course text and the lab README describe the rubric.
rm -rf "$run_dir/course" "$run_dir/$lab/README.md"

cd "$run_dir"
start=$(date +%s)
CLAUDE_CODE_DISABLE_AUTO_MEMORY=1 "$claude_bin" -p "$(cat "$repo/$lab/TASK.md")" \
  --output-format json \
  --allowedTools "Read,Edit,Write,Bash(mvn *),Bash(git status),Bash(git diff *)" \
  > "$out/claude.json" || true
echo "wall_clock_s=$(( $(date +%s) - start ))" > "$out/meta.txt"

# Evidence for scoring: what changed, and does it build?
git add -A
git diff --cached --stat > "$out/diffstat.txt"
git diff --cached > "$out/diff.patch"
if mvn -q verify > "$out/mvn.log" 2>&1; then echo "build=pass" >> "$out/meta.txt"; else echo "build=fail" >> "$out/meta.txt"; fi

cd "$repo"
git worktree remove --force "$run_dir"
echo "Results in $out"
