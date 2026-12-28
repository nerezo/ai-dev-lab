package dev.nerezo.lab.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ToolsTest {

    @TempDir
    Path root;
    Workspace workspace;

    @BeforeEach
    void files() throws IOException {
        Files.createDirectories(root.resolve("src/target"));
        Files.writeString(root.resolve("README.md"), "hello\n");
        Files.writeString(root.resolve("src/A.java"), "class A {}\n");
        Files.writeString(root.resolve("src/target/A.class"), "binary");
        workspace = new Workspace(root);
    }

    @Test
    void resolve_parentPath_throws() {
        assertThrows(IllegalArgumentException.class, () -> workspace.resolve("../outside"));
        assertThrows(IllegalArgumentException.class, () -> workspace.resolve("src/../../outside"));
    }

    @Test
    void resolve_absolutePath_throws() {
        assertThrows(IllegalArgumentException.class, () -> workspace.resolve("/etc/passwd"));
    }

    @Test
    void listFiles_root_listsFilesAndSkipsTarget() throws IOException {
        String out = new ListFilesTool(workspace).run(Map.of("path", "."));

        assertEquals("README.md\nsrc/A.java", out);
    }

    @Test
    void readFile_existingFile_returnsContent() throws IOException {
        assertEquals("class A {}\n", new ReadFileTool(workspace).run(Map.of("path", "src/A.java")));
    }

    @Test
    void readFile_outsideWorkspace_throws() {
        assertThrows(IllegalArgumentException.class, () -> new ReadFileTool(workspace).run(Map.of("path", "../x")));
    }

    @Test
    void tools_allReadOnly_true() {
        assertTrue(new ListFilesTool(workspace).readOnly());
        assertTrue(new ReadFileTool(workspace).readOnly());
    }
}
