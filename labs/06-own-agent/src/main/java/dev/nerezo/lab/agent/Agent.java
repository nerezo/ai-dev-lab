package dev.nerezo.lab.agent;

import com.anthropic.models.messages.ContentBlock;
import com.anthropic.models.messages.ContentBlockParam;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.ToolResultBlockParam;
import com.anthropic.models.messages.ToolUseBlock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A minimal coding agent: the loop that every agent harness, Claude Code included, is built around.
 *
 * <pre>
 * send the task and the tool list to the model
 * while the model stops to use tools:
 *     run each requested tool (asking the Approver first if it changes something)
 *     send all results back in one message
 * return the model's final text
 * </pre>
 *
 * <p>Not thread-safe: use one instance per task, from one thread.
 */
public final class Agent {

    private final AgentConfig config;
    private final ModelClient model;
    private final Map<String, AgentTool> tools = new LinkedHashMap<>();
    private final Approver approver;
    private final Consumer<String> log;

    /**
     * Creates an agent.
     *
     * @param config   model and limits
     * @param model    where requests go; the real API in {@link Main}, a script in tests
     * @param tools    the tools the model may call
     * @param approver asked before any tool that is not read-only runs
     * @param log      receives one line per step, so you can watch the loop
     */
    public Agent(AgentConfig config, ModelClient model, List<AgentTool> tools, Approver approver, Consumer<String> log) {
        this.config = config;
        this.model = model;
        this.approver = approver;
        this.log = log;
        for (AgentTool tool : tools) {
            if (this.tools.putIfAbsent(tool.name(), tool) != null) {
                throw new IllegalArgumentException("duplicate tool name: " + tool.name());
            }
        }
    }

    /**
     * Works on one task until the model stops asking for tools, or the turn limit is reached.
     *
     * @param task what the user wants
     * @return the final answer and how it ended
     */
    public AgentResult run(String task) {
        MessageCreateParams.Builder request = MessageCreateParams.builder()
                .model(config.model())
                .maxTokens(config.maxTokens())
                .system(config.systemPrompt())
                .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.MEDIUM).build())
                .addUserMessage(task);
        tools.values().forEach(tool -> request.addTool(tool.definition()));

        for (int turn = 1; turn <= config.maxTurns(); turn++) {
            Message reply = model.create(request.build());
            request.addMessage(reply); // the whole reply, tool_use blocks included, goes back into the history
            String stop = reply.stopReason().map(StopReason::toString).orElse("none");
            log.accept("turn " + turn + ": stop_reason=" + stop
                    + ", tokens in/out=" + reply.usage().inputTokens() + "/" + reply.usage().outputTokens());

            if (reply.stopReason().equals(java.util.Optional.of(StopReason.TOOL_USE))) {
                request.addUserMessageOfContentBlockParams(runTools(reply));
            } else if (!reply.stopReason().equals(java.util.Optional.of(StopReason.PAUSE_TURN))) {
                return new AgentResult(text(reply), turn, stop);
            }
        }
        return new AgentResult("Stopped: reached the limit of " + config.maxTurns() + " turns.", config.maxTurns(), "max_turns");
    }

    /** Runs every tool call in one reply and returns all results for a single user message. */
    private List<ContentBlockParam> runTools(Message reply) {
        List<ContentBlockParam> results = new ArrayList<>();
        for (ContentBlock block : reply.content()) {
            block.toolUse().ifPresent(use -> results.add(ContentBlockParam.ofToolResult(runTool(use))));
        }
        return results;
    }

    @SuppressWarnings("unchecked")
    private ToolResultBlockParam runTool(ToolUseBlock use) {
        Map<String, Object> input = use._input().convert(Map.class);
        log.accept("  tool " + use.name() + " " + input);
        AgentTool tool = tools.get(use.name());
        String output;
        boolean error = false;
        if (tool == null) {
            output = "Unknown tool: " + use.name();
            error = true;
        } else if (!tool.readOnly() && !approver.approve(use.name(), input)) {
            output = "The user did not allow this call.";
            error = true;
        } else {
            try {
                output = tool.run(input);
            } catch (Exception e) {
                output = e.getClass().getSimpleName() + ": " + e.getMessage();
                error = true;
            }
        }
        log.accept("    -> " + (error ? "error: " : "") + firstLine(output));
        return ToolResultBlockParam.builder().toolUseId(use.id()).content(output).isError(error).build();
    }

    private static String text(Message reply) {
        StringBuilder text = new StringBuilder();
        reply.content().forEach(block -> block.text().ifPresent(t -> text.append(t.text())));
        return text.toString();
    }

    private static String firstLine(String s) {
        int nl = s.indexOf('\n');
        return nl < 0 ? s : s.substring(0, nl) + " ...";
    }
}
