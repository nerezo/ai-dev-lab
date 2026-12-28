package dev.nerezo.lab.agent;

import java.nio.file.Path;

/**
 * The folder the agent may touch. Every path the model sends goes through {@link #resolve(String)}.
 *
 * @param root absolute, normalized root folder
 */
public record Workspace(Path root) {

    /** Normalizes the root and checks it is absolute. */
    public Workspace {
        if (root == null) {
            throw new IllegalArgumentException("root must not be null");
        }
        root = root.toAbsolutePath().normalize();
    }

    /**
     * Turns a path from the model into a path inside the workspace.
     *
     * @param relative a path relative to the root, as the model wrote it
     * @return the absolute path
     * @throws IllegalArgumentException when the path is absolute or leaves the workspace (for example {@code ../..})
     */
    public Path resolve(String relative) {
        if (relative == null || Path.of(relative).isAbsolute()) {
            throw new IllegalArgumentException("path must be relative to the workspace: " + relative);
        }
        Path resolved = root.resolve(relative).normalize();
        if (!resolved.startsWith(root)) {
            throw new IllegalArgumentException("path leaves the workspace: " + relative);
        }
        return resolved;
    }
}
