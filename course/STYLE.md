# Style guide

Every lesson uses the same skeleton and the same voice, so the course reads as one piece and needs no rework before publishing.

## Voice and language

- English, second person ("you"), short and direct sentences.
- Introduce each term of art with a link to the [glossary](glossary.md) the first time it appears.
- Prefer specifics to adjectives: numbers, commands, file paths, output.
- No details specific to this repo's author or personal setup; a reader must be able to reproduce everything on their own machine.

## Lesson skeleton

Use the headings in `_template/lesson.md`, in order. You may add headings; do not remove them.

## Code and commands

- Every command must be copy-pasteable and runnable; sample output goes in a separate block.
- Java examples target Java 21; tests use JUnit 5.
- Write secrets as placeholders such as `<TOKEN>`.

## Version note

Tools change fast. The `tested_with` field in each lesson's front matter lists the tool versions the lesson was verified against. It is the first thing to check during maintenance.
