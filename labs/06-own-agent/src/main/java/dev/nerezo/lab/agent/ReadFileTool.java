package dev.nerezo.lab.agent;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

/** Reads one text file of the workspace. */
public final class ReadFileTool implements AgentTool {

    private static final int MAX_CHARS = 50_000;
    private final Workspace workspace;

    /**
     * Creates the tool.
     *
     * @param workspace the folder it may read from
     */
    public ReadFileTool(Workspace workspace) {
        this.workspace = workspace;
    }

    @Override
    public Tool definition() {
        return Tool.builder()
                .name("read_file")
                .description("Reads a text file of the project and returns its content.")
                .inputSchema(Tool.InputSchema.builder()
                        .properties(JsonValue.from(Map.of("path", Map.of(
                                "type", "string",
                                "description", "File path relative to the project root"))))
                        .required(List.of("path"))
                        .build())
                .build();
    }

    @Override
    public boolean readOnly() {
        return true;
    }

    @Override
    public String run(Map<String, Object> input) throws IOException {
        String content = Files.readString(workspace.resolve(String.valueOf(input.get("path"))));
        return content.length() > MAX_CHARS
                ? content.substring(0, MAX_CHARS) + "\n(truncated: file has " + content.length() + " characters)"
                : content;
    }
}
