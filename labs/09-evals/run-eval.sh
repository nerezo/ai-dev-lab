#!/usr/bin/env bash
# Runs the Lab 2 task several times against the COMMITTED harness and grades every run.
# Usage: labs/09-evals/run-eval.sh <name> [runs]      (default: 3 runs)
# Output: notes/02-context-engineering/<name>-<n>/    one folder per run (from run-experiment.sh)
#         notes/09-evals/<name>.jsonl                  one graded line per run, for report.py
# Each run is a real headless Claude Code session: it takes 1-3 minutes and uses your plan's
# usage (or API credit), like one Lab 2 run. Commit the harness change you want to measure first.
set -euo pipefail

name="${1:?usage: run-eval.sh <name> [runs]}"
runs="${2:-3}"
repo="$(git rev-parse --show-toplevel)"
here="$repo/labs/09-evals"
out="$repo/notes/09-evals"
mkdir -p "$out"
: > "$out/$name.jsonl"

echo "Eval '$name': $runs runs of the Lab 2 task at $(git -C "$repo" rev-parse --short HEAD)"
for i in $(seq 1 "$runs"); do
  echo "--- run $i of $runs"
  "$repo/labs/02-context-engineering/run-experiment.sh" "$name-$i" > /dev/null
  python3 "$here/grade.py" "$repo/notes/02-context-engineering/$name-$i" | tee -a "$out/$name.jsonl"
done
echo
python3 "$here/report.py" "$name"
