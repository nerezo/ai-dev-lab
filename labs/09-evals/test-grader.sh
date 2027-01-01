#!/usr/bin/env bash
# Checks grade.py against hand-made runs whose right answer is known.
# Usage: labs/09-evals/test-grader.sh
set -uo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
failed=0

check() { # <fixture> <expected score> <expected test_names> <description>
  local out score names
  if ! out=$(python3 "$here/grade.py" "$here/fixtures/$1" 2>&1); then
    echo "FAIL $4"; echo "$out" | tail -n 3 | sed 's/^/  /'; failed=1; return
  fi
  score=$(python3 -c 'import json,sys; print(json.load(sys.stdin)["score"])' <<<"$out")
  names=$(python3 -c 'import json,sys; print(json.load(sys.stdin)["rules"]["test_names"])' <<<"$out")
  if [[ "$score" == "$2" && "$names" == "$3" ]]; then
    echo "PASS $4"
  else
    echo "FAIL $4 (score $score, test_names $names; expected $2 and $3)"; failed=1
  fi
}

check good        8 True  "a run that follows every convention scores 8"
check bad-names   7 False "one test name without underscores fails rule 5 only"
check four-parts  7 False "a name with four parts fails rule 5"
check bad         0 False "a run that breaks every convention scores 0"

if (( failed )); then echo; echo "Some checks failed"; exit 1; fi
echo; echo "All checks passed"
