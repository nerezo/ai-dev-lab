package dev.nerezo.lab.ratelimit.core;

import java.time.Duration;

/**
 * Where request counts live. A port: the limiter logic depends on this interface only, and each storage
 * technology (memory, Redis, a database) is an adapter in the {@code store} package.
 *
 * <p>Implementations must be thread-safe: several request threads call them at once.
 */
public interface CounterStore {

    /**
     * Adds one to the counter for a key in one window and returns the new value.
     *
     * @param key         the counter's key, already combined with the window
     * @param expireAfter how long the store may keep the counter; after that it may forget it
     * @return the counter's value after the increment
     */
    long incrementAndGet(String key, Duration expireAfter);
}
