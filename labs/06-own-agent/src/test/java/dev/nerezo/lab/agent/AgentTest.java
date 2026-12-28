package dev.nerezo.lab.agent;

import static dev.nerezo.lab.agent.Fakes.answer;
import static dev.nerezo.lab.agent.Fakes.toolCall;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.ContentBlockParam;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.Tool;
import com.anthropic.models.messages.ToolResultBlockParam;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AgentTest {

    private static final AgentConfig CONFIG = new AgentConfig("claude-opus-5-6", 1000, 5, "test");
    private final List<String> log = new ArrayList<>();
    private final List<String> asked = new ArrayList<>();

    /** A tool that echoes its input, so tests can see what reached it. */
    private static AgentTool echo(String name, boolean readOnly) {
        return new AgentTool() {
            @Override
            public Tool definition() {
                return Tool.builder().name(name).description("echo")
                        .inputSchema(Tool.InputSchema.builder().properties(JsonValue.from(Map.of())).build()).build();
            }

            @Override
            public boolean readOnly() {
                return readOnly;
            }

            @Override
            public String run(Map<String, Object> input) {
                return name + " ran with " + input;
            }
        };
    }

    private Agent agent(Fakes.ScriptedModel model, boolean approve, AgentTool... tools) {
        return new Agent(CONFIG, model, List.of(tools), (tool, input) -> {
            asked.add(tool);
            return approve;
        }, log::add);
    }

    /** The tool_result blocks of the last user message the model received. */
    private static List<ToolResultBlockParam> lastToolResults(Fakes.ScriptedModel model) {
        List<MessageParam> messages = model.requests.get(model.requests.size() - 1).messages();
        MessageParam last = messages.get(messages.size() - 1);
        return last.content().asContentBlockParams().stream()
                .filter(ContentBlockParam::isToolResult).map(ContentBlockParam::asToolResult).toList();
    }

    private static String text(ToolResultBlockParam result) {
        return result.content().orElseThrow().asString();
    }

    @Test
    void run_modelAnswersAtOnce_returnsTextAfterOneTurn() {
        Fakes.ScriptedModel model = new Fakes.ScriptedModel(answer("hello"));

        AgentResult result = agent(model, true).run("say hello");

        assertEquals("hello", result.text());
        assertEquals(1, result.turns());
        assertEquals("end_turn", result.stopReason());
    }

    @Test
    void run_modelCallsTool_sendsResultBackAndReturnsFinalAnswer() {
        Fakes.ScriptedModel model = new Fakes.ScriptedModel(
                toolCall("t1", "look", Map.of("path", ".")), answer("done"));

        AgentResult result = agent(model, true, echo("look", true)).run("look around");

        assertEquals("done", result.text());
        assertEquals(2, result.turns());
        List<ToolResultBlockParam> results = lastToolResults(model);
        assertEquals(1, results.size());
        assertEquals("t1", results.get(0).toolUseId());
        assertEquals("look ran with {path=.}", text(results.get(0)));
        // The second request carries the whole history: task, assistant tool call, tool result.
        assertEquals(3, model.requests.get(1).messages().size());
    }

    @Test
    void run_readOnlyTool_runsWithoutAsking() {
        Fakes.ScriptedModel model = new Fakes.ScriptedModel(toolCall("t1", "look", Map.of()), answer("ok"));

        agent(model, false, echo("look", true)).run("task");

        assertTrue(asked.isEmpty());
    }

    @Test
    void run_writingToolRefused_sendsErrorResultInsteadOfRunning() {
        Fakes.ScriptedModel model = new Fakes.ScriptedModel(toolCall("t1", "write", Map.of()), answer("ok"));

        agent(model, false, echo("write", false)).run("task");

        assertEquals(List.of("write"), asked);
        ToolResultBlockParam result = lastToolResults(model).get(0);
        assertTrue(result.isError().orElse(false));
        assertEquals("The user did not allow this call.", text(result));
    }

    @Test
    void run_unknownTool_sendsErrorResult() {
        Fakes.ScriptedModel model = new Fakes.ScriptedModel(toolCall("t1", "nope", Map.of()), answer("ok"));

        agent(model, true).run("task");

        ToolResultBlockParam result = lastToolResults(model).get(0);
        assertTrue(result.isError().orElse(false));
        assertEquals("Unknown tool: nope", text(result));
    }

    @Test
    void run_modelNeverStops_givesUpAtMaxTurns() {
        Fakes.ScriptedModel model = new Fakes.ScriptedModel(
                toolCall("1", "look", Map.of()), toolCall("2", "look", Map.of()), toolCall("3", "look", Map.of()),
                toolCall("4", "look", Map.of()), toolCall("5", "look", Map.of()), answer("never reached"));

        AgentResult result = agent(model, true, echo("look", true)).run("task");

        assertEquals("max_turns", result.stopReason());
        assertEquals(5, model.requests.size());
        assertFalse(model.replies.isEmpty());
    }

    @Test
    void constructor_duplicateToolNames_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> agent(new Fakes.ScriptedModel(), true, echo("a", true), echo("a", true)));
    }

    @Test
    void constructor_config_zeroMaxTurns_throws() {
        assertThrows(IllegalArgumentException.class, () -> new AgentConfig("m", 1, 0, ""));
    }
}
