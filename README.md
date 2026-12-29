# ai-dev-lab

Lab repository for a course on AI-assisted software development and harness engineering.

## Layout

| Folder | Contents |
| --- | --- |
| `course/` | Publishable lesson write-ups, style guide, glossary, lesson template |
| `labs/NN-*` | Hands-on lab for each module (Java 21 / Maven modules) |
| `.claude/` | The project's own harness: settings, hooks, skills, subagents (grows module by module) |
| `docs/adr/` | Architecture decision records (Module 8) |
| `docs/publishing-plan.md` | Step-by-step plan for publishing the course as videos |
| `CLAUDE.md` | Project instructions for the agent (redesigned in Module 2) |

## Requirements

- Java 21, Maven 3.9+
- Claude Code CLI
- Docker (for sandbox labs)

## Build

```
mvn -q verify
```
