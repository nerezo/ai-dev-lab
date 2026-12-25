#!/usr/bin/env bash
# Checks the result of the /new-lab skill: is labs/<NN-name> a correctly wired Maven module?
# Usage: labs/04-skills-and-subagents/check-new-lab.sh <NN-name>   e.g. 99-demo
# Exit 0 when every check passes, 1 otherwise.
set -uo pipefail

name="${1:?usage: check-new-lab.sh <NN-name>, e.g. 99-demo}"
repo="$(git rev-parse --show-toplevel)"
dir="$repo/labs/$name"
fails=0

check() { # check <description> <command...>
  local what="$1"; shift
  if "$@" >/dev/null 2>&1; then echo "PASS $what"; else echo "FAIL $what"; fails=$((fails + 1)); fi
}

check "name looks like NN-kebab-case"           grep -Eq '^[0-9]{2}-[a-z0-9]+(-[a-z0-9]+)*$' <<<"$name"
check "labs/$name/pom.xml exists"               test -f "$dir/pom.xml"
check "artifactId is lab-$name"                 grep -q "<artifactId>lab-$name</artifactId>" "$dir/pom.xml"
check "parent is ai-dev-lab"                    grep -q "<artifactId>ai-dev-lab</artifactId>" "$dir/pom.xml"
check "no dependency other than junit-jupiter"  bash -c "test -f '$dir/pom.xml' && ! grep -o '<artifactId>[^<]*</artifactId>' '$dir/pom.xml' | grep -v -e ai-dev-lab -e 'lab-$name' -e junit-jupiter"
check "listed in the root pom <modules>"        grep -q "<module>labs/$name</module>" "$repo/pom.xml"
check "src/main/java/dev/nerezo/lab exists"     test -d "$dir/src/main/java/dev/nerezo/lab"
check "src/test/java/dev/nerezo/lab exists"     test -d "$dir/src/test/java/dev/nerezo/lab"
check "README.md exists"                        test -f "$dir/README.md"
check "mvn -q verify passes"                    bash -c "cd '$repo' && mvn -q verify"

if (( fails > 0 )); then echo "$fails check(s) failed"; exit 1; fi
echo "All checks passed"
