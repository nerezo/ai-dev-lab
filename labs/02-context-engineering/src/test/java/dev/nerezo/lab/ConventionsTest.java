package dev.nerezo.lab;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Enforces, without adding a dependency such as ArchUnit, the project convention that
 * configuration and value objects are records: a public constructor that takes two or more
 * parameters (other than a {@link Clock}, which every time-sensitive class takes separately)
 * must bundle them into a record rather than list them as loose parameters.
 *
 * <p>This walks the compiled {@code target/classes} output and loads every class with
 * reflection, so it keeps checking new classes as the module grows; it never has to be told
 * about {@code TokenBucket} by name. ArchUnit would express this rule more cleanly, but adding
 * it is a team decision, not made here.
 */
class ConventionsTest {

    @Test
    void publicConstructors_twoOrMoreNonClockParams_bundledIntoRecord() throws IOException {
        Path classesDir = Path.of("target", "classes");
        if (Files.notExists(classesDir)) {
            return; // no main classes yet, nothing to check
        }
        List<String> violations = new ArrayList<>();

        try (Stream<Path> files = Files.walk(classesDir)) {
            List<Path> classFiles = files.filter(p -> p.toString().endsWith(".class")).toList();
            for (Path classFile : classFiles) {
                String className = toClassName(classesDir, classFile);
                if (className.contains("$")) {
                    continue; // nested, anonymous and synthetic classes
                }
                Class<?> type = loadClass(className);
                if (!Modifier.isPublic(type.getModifiers()) || type.isInterface() || type.isEnum() || type.isRecord()) {
                    continue;
                }
                for (Constructor<?> constructor : type.getConstructors()) {
                    List<Class<?>> nonClockParams =
                            Arrays.stream(constructor.getParameterTypes())
                                    .filter(parameterType -> !parameterType.equals(Clock.class))
                                    .toList();
                    boolean hasRecordParam = nonClockParams.stream().anyMatch(Class::isRecord);
                    if (nonClockParams.size() >= 2 && !hasRecordParam) {
                        violations.add(constructor.toString());
                    }
                }
            }
        }

        assertTrue(
                violations.isEmpty(),
                "Public constructors with 2+ non-Clock parameters must bundle them into a "
                        + "record instead of listing loose parameters:\n"
                        + String.join("\n", violations));
    }

    private static String toClassName(Path classesDir, Path classFile) {
        String relative = classesDir.relativize(classFile).toString();
        String withoutExtension = relative.substring(0, relative.length() - ".class".length());
        return withoutExtension.replace(java.io.File.separatorChar, '.');
    }

    private static Class<?> loadClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new AssertionError("Could not load compiled class " + className, e);
        }
    }
}
