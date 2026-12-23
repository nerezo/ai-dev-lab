#!/usr/bin/env bash
# PostToolUse hook: gives the agent convention feedback right after it writes a .java file.
#
# Input:  hook event JSON on stdin (tool_name, tool_input.file_path, ...).
# Output: exit 0 = all good (nothing shown to the agent)
#         exit 2 = problems found; stderr is shown to the agent next to the tool result
# Registered in .claude/settings.json; see labs/03-permissions-and-hooks/README.md.
set -uo pipefail

input="$(cat)"
file="$(jq -r '.tool_input.file_path // empty' <<<"$input" 2>/dev/null)" || exit 0
project="${CLAUDE_PROJECT_DIR:-$(pwd)}"

# Only Java sources inside a lab module.
case "$file" in
  *.java) ;;
  *) exit 0 ;;
esac
rel="${file#"$project"/}"
case "$rel" in
  labs/*/src/*) ;;
  *) exit 0 ;;
esac
module="$(cut -d/ -f1-2 <<<"$rel")"   # e.g. labs/02-context-engineering

problems=""

# Check 1 (instant, text only): time must come from an injected Clock.
if [[ "$rel" == */src/main/* ]]; then
  hits="$(grep -nE 'System\.currentTimeMillis\(|System\.nanoTime\(|Instant\.now\(\)' "$file" || true)"
  if [[ -n "$hits" ]]; then
    problems+="Convention: get the time from an injected java.time.Clock, not from the system clock.\n"
    problems+="$(sed "s|^|  $rel:|" <<<"$hits")\n"
  fi
fi

# Check 2 (a few seconds): compile the module and run its ConventionsTest, if it has one.
if [[ -f "$project/$module/pom.xml" ]] && grep -rqs "class ConventionsTest" "$project/$module/src/test"; then
  if ! out="$(cd "$project" && mvn -q -o -pl "$module" test -Dtest=ConventionsTest -Dsurefire.failIfNoSpecifiedTests=false 2>&1)"; then
    problems+="ConventionsTest failed for $module:\n"
    problems+="$(grep -E 'must|^public |\.java:\[' <<<"$out" | sort -u | head -15)\n"
  fi
fi

if [[ -n "$problems" ]]; then
  printf "Hook check-java found problems in %s:\n%b" "$rel" "$problems" >&2
  exit 2
fi
exit 0
