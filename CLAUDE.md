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

## Code conventions

- Packages are `dev.nerezo.lab.<domain>`, where `<domain>` is a short noun for the concept: `ratelimit`, `billing` (not `ratelimiter`, `billingservice`).
- Inject a `java.time.Clock` through the constructor whenever code needs the time. Never call `System.currentTimeMillis()`, `System.nanoTime()` or `Instant.now()` without a clock. Tests use `Clock.fixed(...)` or a small mutable test clock.
- Configuration (limits, windows, capacities) is passed as one `record` that validates in its compact constructor, never as loose constructor parameters. Value objects are records too.
- Do not add dependencies (one exception: `labs/06-own-agent` uses the official Anthropic Java SDK). Tests use plain JUnit 5 assertions (`org.junit.jupiter.api.Assertions`): no AssertJ, Hamcrest or Mockito.
- Name test methods `method_condition_expected`, e.g. `tryAcquire_bucketEmpty_returnsFalse`, `constructor_negativeCapacity_throws`.
- Every public type and public method has Javadoc. A class used from several threads must be thread-safe and say how in its class Javadoc.

## Workflow

- Before you report a task as done, run `mvn -q -B verify` and make sure it passes.
- Keep your changes inside the module you were asked to work on.

<!-- Intentionally short. We will measure and improve it in Module 2 (context engineering). -->
