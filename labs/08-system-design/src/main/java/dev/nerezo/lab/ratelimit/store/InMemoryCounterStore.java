package dev.nerezo.lab.ratelimit.store;

import dev.nerezo.lab.ratelimit.core.CounterStore;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Counts in this JVM's memory. Correct for one instance only: with several instances behind a load balancer
 * each one counts separately, so a key gets {@code limit} requests per instance. Lab 8's design task is about
 * replacing it.
 *
 * <p>Thread-safe: counters are {@link AtomicLong}s in a {@link ConcurrentHashMap}. It never expires counters,
 * which is acceptable for a lab and not for production.
 */
public final class InMemoryCounterStore implements CounterStore {

    private final ConcurrentHashMap<String, AtomicLong> counters = new ConcurrentHashMap<>();

    /** Creates an empty store. */
    public InMemoryCounterStore() {
    }

    @Override
    public long incrementAndGet(String key, Duration expireAfter) {
        return counters.computeIfAbsent(key, k -> new AtomicLong()).incrementAndGet();
    }
}
