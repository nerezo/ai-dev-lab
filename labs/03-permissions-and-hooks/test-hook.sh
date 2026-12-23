#!/usr/bin/env bash
# Tests check-java.sh without Claude: feeds it sample hook input and checks the exit code.
# Usage: labs/03-permissions-and-hooks/test-hook.sh
set -uo pipefail
project="$(git rev-parse --show-toplevel)"
hook="$project/.claude/hooks/check-java.sh"
lab="$project/labs/03-permissions-and-hooks"
demo_dir="$project/labs/02-context-engineering/src/main/java/dev/nerezo/lab/demo"
failures=0

run() { # name, payload file, expected exit code
  local name="$1" payload="$2" expected="$3" actual
  sed "s|__PROJECT__|$project|g" "$lab/payloads/$payload" \
    | CLAUDE_PROJECT_DIR="$project" "$hook" 2>"$lab/.last-stderr"
  actual=$?
  if [[ "$actual" == "$expected" ]]; then
    echo "PASS $name (exit $actual)"
  else
    echo "FAIL $name: expected exit $expected, got $actual"; cat "$lab/.last-stderr"; failures=$((failures + 1))
  fi
}

mkdir -p "$demo_dir"
trap 'rm -rf "$demo_dir" "$lab/.last-stderr"' EXIT

# 1. A file that breaks the Clock rule and the record rule must be reported.
cat > "$demo_dir/Stopwatch.java" <<'JAVA'
package dev.nerezo.lab.demo;
public class Stopwatch {
    public Stopwatch(long limit, int laps) { }
    public long now() { return System.currentTimeMillis(); }
}
JAVA
run "bad Java file is reported" write-bad-time.json 2
echo "  hook said:"; sed 's/^/    /' "$lab/.last-stderr"

# 2. A file that follows the conventions must pass.
cat > "$demo_dir/Stopwatch.java" <<'JAVA'
package dev.nerezo.lab.demo;
import java.time.Clock;
public class Stopwatch {
    private final Clock clock;
    public Stopwatch(Clock clock) { this.clock = clock; }
    public long now() { return clock.millis(); }
}
JAVA
run "good Java file passes" write-bad-time.json 0

# 3. Non-Java files are ignored.
run "markdown is ignored" write-markdown.json 0

exit "$failures"
