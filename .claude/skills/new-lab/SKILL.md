---
name: new-lab
description: Creates a new lab module under labs/. Use when starting a new lab.
argument-hint: "[NN-name]"
disable-model-invocation: true
---

Create the lab module labs/$ARGUMENTS.

Current root modules:
!`grep '<module>' pom.xml`

Use this pom as the template:
!`cat labs/02-context-engineering/pom.xml`

Steps:
1. Create src/main/java and src/test/java under labs/$ARGUMENTS.
2. Copy the template pom and change only the artifactId (and name) to match $ARGUMENTS.
3. Add <module>labs/$ARGUMENTS</module> to the root pom.xml.
4. Create README.md with these sections: Goal, Task, How to run, Results.
6. Do not add any Java classes or tests.

Finish by running `labs/04-skills-and-subagents/check-new-lab.sh $ARGUMENTS` and report its output.