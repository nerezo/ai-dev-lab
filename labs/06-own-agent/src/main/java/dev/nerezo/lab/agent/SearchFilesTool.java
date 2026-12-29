package dev.nerezo.lab.agent;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;

import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.stream.Stream;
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
        Path dir = workspace.resolve(String.valueOf(input.get("path")));
        List<String> matches = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(dir)) {
            List<Path> files = walk.filter(Files::isRegularFile)
                    .filter(p -> {
                        String s = workspace.root().relativize(p).toString();
                        return !s.contains("/target/") && !s.startsWith("target/") && !s.startsWith(".git/");
                    })
                    .sorted()
                    .toList();

            for (Path file : files) {
                List<String> lines;
                try {
                    lines = Files.readAllLines(file);
                } catch (MalformedInputException e) {
                    continue; // metin olmayan dosyayı atla
                }
                for (int i = 0; i < lines.size(); i++) {
                    if (lines.get(i).contains(text)) {
                        if (matches.size() == MAX_MATCHES) {
                            matches.add("(more matches not shown)");
                            return String.join("\n", matches);
                        }
                        matches.add(workspace.root().relativize(file) + ":" + (i + 1) + ": " + lines.get(i));
                    }
                }
            }
        }
        return matches.isEmpty() ? "No matches." : String.join("\n", matches);
    }
}
