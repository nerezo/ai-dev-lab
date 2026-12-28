package dev.nerezo.lab.agent;

import java.util.Map;

/** Decides whether a tool that changes something may run. The agent's own permission prompt. */
@FunctionalInterface
public interface Approver {

    /**
     * Asks for approval.
     *
     * @param toolName the tool the model wants to call
     * @param input    the arguments it wants to call it with
     * @return true to run the tool, false to refuse it
     */
    boolean approve(String toolName, Map<String, Object> input);
}
