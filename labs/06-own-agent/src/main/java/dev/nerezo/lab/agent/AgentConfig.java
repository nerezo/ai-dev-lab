package dev.nerezo.lab.agent;

/**
 * Settings for one {@link Agent}.
 *
 * @param model        model id, such as {@code claude-opus-5-6}
 * @param maxTokens    output token cap for each model call
 * @param maxTurns     how many model calls one task may use before the agent gives up
 * @param systemPrompt instructions sent with every call
 */
public record AgentConfig(String model, long maxTokens, int maxTurns, String systemPrompt) {

    /** Validates the settings. */
    public AgentConfig {
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("model must not be blank");
        }
        if (maxTokens < 1) {
            throw new IllegalArgumentException("maxTokens must be positive");
        }
        if (maxTurns < 1) {
            throw new IllegalArgumentException("maxTurns must be positive");
        }
        if (systemPrompt == null) {
            throw new IllegalArgumentException("systemPrompt must not be null");
        }
    }
}
