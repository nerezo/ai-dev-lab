package dev.nerezo.lab.agent;

import com.anthropic.models.messages.Tool;
import java.util.Map;

/** A tool the agent can offer to the model and run on its behalf. */
public interface AgentTool {

    /**
     * The definition sent to the model: name, description and input schema.
     *
     * @return the tool definition
     */
    Tool definition();

    /**
     * Whether the tool only reads. Tools that change something need the {@link Approver}'s yes.
     *
     * @return true when the tool has no side effects
     */
    boolean readOnly();

    /**
     * Runs the tool.
     *
     * @param input the arguments the model sent, parsed from JSON; treat them as untrusted
     * @return the result text the model will read
     * @throws Exception when the tool fails; the message is sent to the model as an error result
     */
    String run(Map<String, Object> input) throws Exception;

    /**
     * The tool's name, taken from its definition.
     *
     * @return the name the model uses to call it
     */
    default String name() {
        return definition().name();
    }
}
