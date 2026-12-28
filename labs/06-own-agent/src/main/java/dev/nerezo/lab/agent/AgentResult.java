package dev.nerezo.lab.agent;

/**
 * What one {@link Agent#run(String)} produced.
 *
 * @param text       the model's final text, or why the agent stopped
 * @param turns      how many model calls were made
 * @param stopReason the last stop reason, or {@code max_turns} when the agent gave up
 */
public record AgentResult(String text, int turns, String stopReason) {

    /** Validates the result. */
    public AgentResult {
        if (text == null || stopReason == null) {
            throw new IllegalArgumentException("text and stopReason must not be null");
        }
        if (turns < 0) {
            throw new IllegalArgumentException("turns must not be negative");
        }
    }
}
