package dev.nerezo.lab.agent;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Lists the files under a folder of the workspace, skipping build output and git data. */
public final class ListFilesTool implements AgentTool {

    private static final int MAX_FILES = 200;
    private final Workspace workspace;

    /**
     * Creates the tool.
     *
     * @param workspace the folder it may list
     */
    public ListFilesTool(Workspace workspace) {
        this.workspace = workspace;
    }

    @Override
    public Tool definition() {
        return Tool.builder()
                .name("list_files")
                .description("Lists files under a folder of the project, relative to the project root. "
                        + "Use it to find files before reading them.")
                .inputSchema(Tool.InputSchema.builder()
                        .properties(JsonValue.from(Map.of("path", Map.of(
                                "type", "string",
                                "description", "Folder relative to the project root; \".\" for the root"))))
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
        Path dir = workspace.resolve(String.valueOf(input.get("path")));
        try (Stream<Path> files = Files.walk(dir)) {
            List<String> names = files.filter(Files::isRegularFile)
                    .map(p -> workspace.root().relativize(p).toString())
                    .filter(p -> !p.contains("/target/") && !p.startsWith(".git/") && !p.startsWith("target/"))
                    .sorted()
                    .collect(Collectors.toList());
            String listed = names.stream().limit(MAX_FILES).collect(Collectors.joining("\n"));
            return names.size() > MAX_FILES ? listed + "\n(" + (names.size() - MAX_FILES) + " more)" : listed;
        }
    }
}
