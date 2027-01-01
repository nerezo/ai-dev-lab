#!/usr/bin/env python3
"""Summarises one or more evals written by run-eval.sh, side by side.

Usage: report.py <name> [<name> ...]
Reads notes/09-evals/<name>.jsonl from the repository root (run it from anywhere inside the repo).
"""
import json
import subprocess
import sys
from pathlib import Path
from statistics import mean

RULES = ["package", "clock", "config_record", "no_dependencies",
         "test_names", "javadoc", "ran_verify", "stayed_inside"]


def load(root, name):
    """Returns the graded runs of one eval."""
    path = root / "notes" / "09-evals" / f"{name}.jsonl"
    if not path.exists():
        sys.exit(f"no results for '{name}': {path} does not exist (run run-eval.sh {name} first)")
    return [json.loads(line) for line in path.read_text().splitlines() if line.strip()]


def avg(runs, key, fmt):
    """Mean of one numeric field, formatted, or '-' when no run has it."""
    values = [r[key] for r in runs if r.get(key) is not None]
    return fmt.format(mean(values)) if values else "-"


def main(names):
    """Prints the table."""
    root = Path(subprocess.run(["git", "rev-parse", "--show-toplevel"],
                               capture_output=True, text=True, check=True).stdout.strip())
    evals = {n: load(root, n) for n in names}
    rows = [("runs", {n: str(len(r)) for n, r in evals.items()}),
            ("mean score (of 8)", {n: avg(r, "score", "{:.1f}") for n, r in evals.items()}),
            ("lowest score", {n: str(min(x["score"] for x in r)) if r else "-" for n, r in evals.items()}),
            ("build passed", {n: f'{sum(x.get("build") == "pass" for x in r)}/{len(r)}' for n, r in evals.items()})]
    rows += [(f"  {rule}", {n: f'{sum(x["rules"][rule] for x in r)}/{len(r)}' for n, r in evals.items()})
             for rule in RULES]
    rows += [("mean turns", {n: avg(r, "num_turns", "{:.0f}") for n, r in evals.items()}),
             ("mean cost (USD)", {n: avg(r, "total_cost_usd", "{:.2f}") for n, r in evals.items()}),
             ("mean time (s)", {n: avg(r, "wall_clock_s", "{:.0f}") for n, r in evals.items()})]
    width = max(len(label) for label, _ in rows)
    cols = [max(len(n), 8) for n in names]
    print(" " * width + "  " + "  ".join(n.rjust(c) for n, c in zip(names, cols)))
    for label, values in rows:
        print(label.ljust(width) + "  " + "  ".join(values[n].rjust(c) for n, c in zip(names, cols)))


if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    main(sys.argv[1:])
