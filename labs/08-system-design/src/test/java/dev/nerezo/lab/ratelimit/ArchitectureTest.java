package dev.nerezo.lab.ratelimit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Fitness functions: the design decisions of this module, written as tests so the build fails when code
 * drifts away from them. They read the source files, so they need no library.
 */
class ArchitectureTest {

    private static final Path SOURCES = Path.of("src/main/java/dev/nerezo/lab/ratelimit");

    /** Every main source file of one sub-package, as path to content. */
    private static Map<String, String> sourcesOf(String subPackage) throws IOException {
        Map<String, String> files = new TreeMap<>();
        try (Stream<Path> walk = Files.walk(SOURCES.resolve(subPackage))) {
            for (Path p : walk.filter(f -> f.toString().endsWith(".java")).toList()) {
                files.put(SOURCES.relativize(p).toString(), Files.readString(p));
            }
        }
        return files;
    }

    /** The files whose content contains any of the given strings, with the string found. */
    private static List<String> filesContaining(Map<String, String> files, String... needles) {
        return files.entrySet().stream()
                .flatMap(e -> Stream.of(needles).filter(e.getValue()::contains).map(n -> e.getKey() + " uses " + n))
                .toList();
    }

    // Decision (ADR 0001, from the lab): the limiter logic depends on the CounterStore port only, never on
    // a storage adapter. Then adding Redis is a new class in store/, and core/ does not change.
    @Test
    void core_storeAdapters_notImported() throws IOException {
        assertEquals(List.of(), filesContaining(sourcesOf("core"), "import dev.nerezo.lab.ratelimit.store."),
                "core/ must depend on the CounterStore port, not on a storage adapter");
    }

    // LAB 8, PART 3: delete the @Disabled line and write this rule.
    // Decision: core/ gets the time only from the injected Clock, so tests can control it and every
    // instance computes windows the same way. Which three calls should never appear in core/?
    @Test
    void core_systemClock_neverRead() throws IOException {
        assertEquals(List.of(), filesContaining(sourcesOf("core"), "System.currentTimeMillis()", "System.nanoTime()", "Instant.now()"),
                "core/ must read the time from the injected Clock only");
    }
}
