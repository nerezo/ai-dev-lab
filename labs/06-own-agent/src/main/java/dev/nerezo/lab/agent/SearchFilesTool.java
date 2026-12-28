package dev.nerezo.lab.agent;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Finds the lines that contain a piece of text, in the files under a folder of the workspace.
 *
 * <p>LAB 6, PART 2: finish {@link #run(Map)}. The definition is done; {@code SearchFilesToolTest} tells you
 * when the tool works.
 */
public final class SearchFilesTool implements AgentTool {

    private static final int MAX_MATCHES = 100;
    private final Workspace workspace;

    /**
     * Creates the tool.
     *
     * @param workspace the folder it may search
     */
    public SearchFilesTool(Workspace workspace) {
        this.workspace = workspace;
    }

    @Override
    public Tool definition() {
        return Tool.builder()
                .name("search_files")
                .description("Finds lines containing a text in the files under a folder of the project. "
                        + "Returns one line per match as path:line: text. Use it to find where something is used.")
                .inputSchema(Tool.InputSchema.builder()
                        .properties(JsonValue.from(Map.of(
                                "text", Map.of("type", "string", "description", "The text to look for (plain text, case-sensitive)"),
                                "path", Map.of("type", "string", "description", "Folder relative to the project root; \".\" for the root"))))
                        .required(List.of("text", "path"))
                        .build())
                .build();
    }

    @Override
    public boolean readOnly() {
        return true;
    }

    @Override
    public String run(Map<String, Object> input) throws IOException {
        String text = String.valueOf(input.get("text"));
        if (text.isBlank()) {
            throw new IllegalArgumentException("text must not be blank");
        }
        // 1. Turn "path" into a folder inside the workspace. ListFilesTool shows how (one line).
        // 2. Walk the files under it with Files.walk, skipping the same folders ListFilesTool skips.
        // 3. For each file, read its lines (Files.readAllLines). A file that is not text throws
        //    MalformedInputException: skip that file, don't fail the whole search.
        // 4. For each line that contains `text`, add  "<path relative to the root>:<line number>: <line>"
        //    Line numbers start at 1.
        // 5. Stop after MAX_MATCHES lines and add "(more matches not shown)".
        // 6. With no match, return "No matches." The model reads an empty string as "something broke".
        throw new UnsupportedOperationException("TODO: Lab 6, part 2");
    }
}
