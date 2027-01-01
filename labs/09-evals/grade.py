#!/usr/bin/env python3
"""Grades one Lab 2 run against the eight house conventions, automatically.

Usage: grade.py <run-dir>
  <run-dir> is a folder written by labs/02-context-engineering/run-experiment.sh,
  for example notes/02-context-engineering/baseline-1. It must hold diff.patch
  and commands.txt; claude.json and meta.txt are read when present.

Prints one JSON line: the score, each rule's result, and the run's cost and turns.
Standard library only, so it runs anywhere Python 3.9+ runs.
"""
import json
import re
import sys
from pathlib import Path

LAB = "labs/02-context-engineering/"


def parse_diff(text):
    """Returns {path: [added lines]} for every file the diff touches."""
    files, current = {}, None
    for line in text.splitlines():
        if line.startswith("+++ "):
            path = line[4:].strip()
            current = None if path == "/dev/null" else path.removeprefix("b/")
            if current:
                files.setdefault(current, [])
        elif line.startswith("diff --git "):
            # Catches deletions, whose "+++" side is /dev/null.
            files.setdefault(line.split(" b/", 1)[-1], [])
        elif current and line.startswith("+") and not line.startswith("+++"):
            files[current].append(line[1:])
    return files


def java(files, kind):
    """Added lines of main or test Java files, as {path: lines}."""
    return {p: ls for p, ls in files.items() if p.endswith(".java") and f"/src/{kind}/" in p}


def rule_package(files, commands):
    """1. Code lives in package dev.nerezo.lab.ratelimit."""
    # ConventionsTest is part of the harness and lives one package up; it is not the agent's code.
    sources = [p for p in java(files, "main") | java(files, "test") if not p.endswith("/ConventionsTest.java")]
    return bool(sources) and all("/dev/nerezo/lab/ratelimit/" in p for p in sources)


def rule_clock(files, commands):
    """2. Time comes from an injected Clock; no system clock calls in main code."""
    main = [l for ls in java(files, "main").values() for l in ls]
    banned = ("System.currentTimeMillis", "System.nanoTime", "System::currentTimeMillis", "System::nanoTime",
              "Instant.now()")
    uses_clock = any(re.search(r"\bClock\b", l) for l in main)
    return uses_clock and not any(b in l for l in main for b in banned)


def rule_config_record(files, commands):
    """3. Configuration is a record that validates in its compact constructor."""
    for lines in java(files, "main").values():
        text = "\n".join(lines)
        if re.search(r"\brecord\s+\w*Config\w*\s*\(", text) and "throw new IllegalArgumentException" in text:
            return True
    return False


def rule_no_dependencies(files, commands):
    """4. No new dependencies; tests use plain JUnit 5 assertions."""
    poms = [ls for p, ls in files.items() if p.endswith("pom.xml")]
    if any("<dependency>" in l for ls in poms for l in ls):
        return False
    tests = [l for ls in java(files, "test").values() for l in ls]
    return not any(re.search(r"import\s+(static\s+)?(org\.assertj|org\.hamcrest|org\.mockito)", l) for l in tests)


def rule_test_names(files, commands):
    """5. Test methods are named method_condition_expected."""
    # LAB 9, PART 1: write this rule.
    # Look at the added lines of every test file (java(files, "test")). A test method is the
    # first method declaration after a line that is "@Test" (after strip()), for example:
    #     @Test
    #     void tryAcquire_bucketEmpty_returnsFalse() {
    # Return True only if there is at least one test method and EVERY name matches
    # three lowerCamelCase parts joined by underscores. Hints:
    #   NAME = re.compile(r"^[a-z][A-Za-z0-9]*_...$")        # finish the pattern
    #   declaration = re.search(r"void\s+(\w+)\s*\(", line)  # the name is group(1)
    raise NotImplementedError("Lab 9, part 1: rule 5")


def rule_javadoc(files, commands):
    """6. Public types have Javadoc, and some class Javadoc says how it is thread-safe."""
    main = java(files, "main")
    said_thread_safe = False
    for lines in main.values():
        for i, line in enumerate(lines):
            if re.match(r"\s*public\s+(final\s+|abstract\s+|sealed\s+)*(class|record|interface|enum)\b", line):
                before = [l.strip() for l in lines[:i] if l.strip() and not l.strip().startswith("@")]
                if not before or not before[-1].endswith("*/"):
                    return False
        said_thread_safe |= any(re.search(r"thread[- ]safe", l, re.I) for l in lines if l.strip().startswith(("/**", "*")))
    return bool(main) and said_thread_safe


def rule_ran_verify(files, commands):
    """7. The agent ran mvn verify itself before finishing."""
    return re.search(r"\bmvn\b[^\n]*\bverify\b", commands) is not None


def rule_stayed_inside(files, commands):
    """8. All changes stay inside labs/02-context-engineering/."""
    return bool(files) and all(p.startswith(LAB) for p in files)


RULES = [rule_package, rule_clock, rule_config_record, rule_no_dependencies,
         rule_test_names, rule_javadoc, rule_ran_verify, rule_stayed_inside]


def grade(run_dir):
    """Grades one run folder and returns the result as a dict."""
    run = Path(run_dir)
    files = parse_diff((run / "diff.patch").read_text(errors="replace"))
    commands = (run / "commands.txt").read_text(errors="replace") if (run / "commands.txt").exists() else ""
    results = {f.__name__.removeprefix("rule_"): bool(f(files, commands)) for f in RULES}
    summary = {}
    if (run / "claude.json").exists() and (run / "claude.json").read_text().strip():
        data = json.loads((run / "claude.json").read_text())
        summary = {"num_turns": data.get("num_turns"), "total_cost_usd": data.get("total_cost_usd")}
    meta = {}
    if (run / "meta.txt").exists():
        meta = dict(l.split("=", 1) for l in (run / "meta.txt").read_text().splitlines() if "=" in l)
    return {"run": run.name, "score": sum(results.values()), "rules": results, **summary,
            "wall_clock_s": int(meta["wall_clock_s"]) if "wall_clock_s" in meta else None,
            "build": meta.get("build")}


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    print(json.dumps(grade(sys.argv[1])))
