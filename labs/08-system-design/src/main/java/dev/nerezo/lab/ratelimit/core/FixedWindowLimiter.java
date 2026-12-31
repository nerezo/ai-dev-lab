package dev.nerezo.lab.ratelimit.core;

import dev.nerezo.lab.ratelimit.LimitConfig;
import dev.nerezo.lab.ratelimit.RateLimiter;
import java.time.Clock;

/**
 * Fixed-window limiter: time is cut into windows of equal length and each key may make {@code limit}
 * requests per window. Simple and cheap (one counter per key and window); the known weakness is a burst of up
 * to twice the limit around a window boundary.
 *
 * <p>Thread-safe as long as the {@link CounterStore} is: this class keeps no mutable state of its own.
 */
public final class FixedWindowLimiter implements RateLimiter {

    private final LimitConfig config;
    private final CounterStore store;
    private final Clock clock;

    /**
     * Creates a limiter.
     *
     * @param config the limit and window
     * @param store  where counts are kept; shared by all instances of the service in a distributed setup
     * @param clock  the time source
     */
    public FixedWindowLimiter(LimitConfig config, CounterStore store, Clock clock) {
        this.config = config;
        this.store = store;
        this.clock = clock;
    }

    @Override
    public boolean tryAcquire(String key) {
        long windowMillis = config.window().toMillis();
        long window = clock.millis() / windowMillis;
        long count = store.incrementAndGet(key + ":" + window, config.window().multipliedBy(2));
        return count <= config.limit();
    }
}
