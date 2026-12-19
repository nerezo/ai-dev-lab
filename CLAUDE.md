# ai-dev-lab

Course lab repository. Java 21 + Maven multi-module.

- Build and test: `mvn -q verify`
- Each lab is its own Maven module under `labs/NN-name/`; add new modules to the `<modules>` list in the root `pom.xml`.
- Tests use JUnit 5.
- All repository content is written in English.

## Course content

This repo is the source of a course that will be published.

- Lessons live in `course/modules/NN-slug/lesson.md`; start a new lesson by copying `course/_template/lesson.md`.
- Follow `course/STYLE.md` when writing lessons; add new terms to `course/glossary.md`.
- When a lesson is added, update the syllabus table in `course/README.md`.

<!-- Intentionally short. We will measure and improve it in Module 2 (context engineering). -->
