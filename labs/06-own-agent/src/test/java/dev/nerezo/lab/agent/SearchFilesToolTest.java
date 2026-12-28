package dev.nerezo.lab.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// LAB 6, PART 2: delete the next line, then make these tests pass.
@Disabled("Lab 6, part 2: remove this line once you start on SearchFilesTool")
class SearchFilesToolTest {

    @TempDir
    Path root;
    SearchFilesTool tool;

    @BeforeEach
    void files() throws IOException {
        Files.createDirectories(root.resolve("src/target"));
        Files.writeString(root.resolve("src/A.java"), "class A {\n  Clock clock;\n}\n");
        Files.writeString(root.resolve("src/B.java"), "class B {}\n");
        Files.writeString(root.resolve("src/target/A.java"), "Clock in build output\n");
        Files.write(root.resolve("src/logo.png"), new byte[] {(byte) 0xC3, (byte) 0x28, 'C', 'l', 'o', 'c', 'k'});
        tool = new SearchFilesTool(new Workspace(root));
    }

    @Test
    void run_textFound_returnsPathLineAndText() throws IOException {
        assertEquals("src/A.java:2:   Clock clock;", tool.run(Map.of("text", "Clock", "path", ".")));
    }

    @Test
    void run_noMatch_saysSo() throws IOException {
        assertEquals("No matches.", tool.run(Map.of("text", "Instant.now", "path", "src")));
    }

    @Test
    void run_binaryFile_isSkipped() throws IOException {
        assertTrue(tool.run(Map.of("text", "Clock", "path", "src")).startsWith("src/A.java:2:"));
    }

    @Test
    void run_pathOutsideWorkspace_throws() {
        assertThrows(IllegalArgumentException.class, () -> tool.run(Map.of("text", "x", "path", "../")));
    }

    @Test
    void run_blankText_throws() {
        assertThrows(IllegalArgumentException.class, () -> tool.run(Map.of("text", " ", "path", ".")));
    }
}
