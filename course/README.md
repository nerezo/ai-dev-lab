# AI-Assisted Software Development and Harness Engineering

A hands-on course for experienced developers on configuring, using and maintaining AI coding agents.
Primary tool: Claude Code. Lab language: Java 21 + Maven.

> Status: draft. Lessons are written here as they are taught, then prepared for publication.

## Who it is for

- Developers with years of experience who already use AI assistants daily and want to design the system around them deliberately.
- The course does not teach coding. It teaches the system around the model: instructions, permissions, hooks, skills, MCP, evals.

## Syllabus

| # | Module | Lesson | Lab |
| --- | --- | --- | --- |
| 0 | Harness audit (foundations and setup) | [modules/00-harness-audit](modules/00-harness-audit/lesson.md) | [labs/00-harness-audit](../labs/00-harness-audit) |
| 1 | Daily work with Claude Code | Folded into Lesson 0 | – |
| 2 | Context engineering | [modules/02-context-engineering](modules/02-context-engineering/lesson.md) | [labs/02-context-engineering](../labs/02-context-engineering) |
| 3 | Harness I: permissions and hooks | [modules/03-permissions-and-hooks](modules/03-permissions-and-hooks/lesson.md) | [labs/03-permissions-and-hooks](../labs/03-permissions-and-hooks) |
| 4 | Harness II: skills, commands and subagents | [modules/04-skills-and-subagents](modules/04-skills-and-subagents/lesson.md) | [labs/04-skills-and-subagents](../labs/04-skills-and-subagents) |
| 5 | Harness III: MCP | [modules/05-mcp](modules/05-mcp/lesson.md) | [labs/05-mcp](../labs/05-mcp) |
| 6 | Building your own agent | [modules/06-own-agent](modules/06-own-agent/lesson.md) | [labs/06-own-agent](../labs/06-own-agent) |
| 7 | AI software development workflows | [modules/07-dev-workflows](modules/07-dev-workflows/lesson.md) | [labs/07-dev-workflows](../labs/07-dev-workflows) |
| 8 | System design with AI | [modules/08-system-design](modules/08-system-design/lesson.md) | [labs/08-system-design](../labs/08-system-design) |
| 9 | Evals, observability and maintenance | [modules/09-evals](modules/09-evals/lesson.md) | [labs/09-evals](../labs/09-evals) |
| 11 | Capstone: a small service, built with your own harness | [modules/11-capstone](modules/11-capstone/lesson.md) | your `labs/11-<service>` module |

## Folder layout

```
course/
  README.md            This file: course overview and table of contents
  STYLE.md             Writing rules every lesson follows
  glossary.md          Glossary of terms
  _template/lesson.md  Template for new lessons
  modules/NN-slug/
    lesson.md          Lesson text
    assets/            Images, diagrams
labs/NN-slug/          Lesson code (Maven module)
```
