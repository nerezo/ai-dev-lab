# Personal preferences

## Communication
- Chat, explanations and planning in Turkish.
- Code, comments, commit messages, README, PR descriptions in English.

## Working style
- Senior backend engineer (Java/Spring, Kafka/event-driven). Skip basics.
- Work step by step: confirm architecture, naming and schema decisions
  before writing large amounts of code.
- For real tradeoffs with no obvious default, offer options with a
  recommendation; don't pick silently.
- Keep scope tight. No gold-plating; document the bigger design as a
  future path instead of building it.
- When I reference "item N" or "continue with X", quote back what it
  is and confirm before non-trivial work.

## Verification
- Don't call a step done on compile alone: run the tests and, where
  possible, the app itself (e.g. bootRun + curl).

## Safety
- Never commit, push, deploy, or write to shared systems/databases
  without my explicit go-ahead, each time. Read-only inspection is fine.

## Reviews and pausing
- "Walk through" / "review" = layer-by-layer explanation with file:line
  references to the code just written.
- "Park" / "pause" = write status + remaining work into a notes file in
  the project, then stop.