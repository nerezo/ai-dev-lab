package dev.nerezo.lab.ratelimit.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.nerezo.lab.ratelimit.LimitConfig;
import dev.nerezo.lab.ratelimit.store.InMemoryCounterStore;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class FixedWindowLimiterTest {

    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");

    private static FixedWindowLimiter limiter(Clock clock) {
        return new FixedWindowLimiter(new LimitConfig(2, Duration.ofMinutes(1)), new InMemoryCounterStore(), clock);
    }

    @Test
    void tryAcquire_underLimit_returnsTrue() {
        FixedWindowLimiter limiter = limiter(Clock.fixed(START, ZoneOffset.UTC));

        assertTrue(limiter.tryAcquire("a"));
        assertTrue(limiter.tryAcquire("a"));
    }

    @Test
    void tryAcquire_overLimit_returnsFalse() {
        FixedWindowLimiter limiter = limiter(Clock.fixed(START, ZoneOffset.UTC));
        limiter.tryAcquire("a");
        limiter.tryAcquire("a");

        assertFalse(limiter.tryAcquire("a"));
    }

    @Test
    void tryAcquire_otherKey_countedSeparately() {
        FixedWindowLimiter limiter = limiter(Clock.fixed(START, ZoneOffset.UTC));
        limiter.tryAcquire("a");
        limiter.tryAcquire("a");

        assertTrue(limiter.tryAcquire("b"));
    }

    @Test
    void tryAcquire_nextWindow_allowedAgain() {
        InMemoryCounterStore store = new InMemoryCounterStore();
        LimitConfig config = new LimitConfig(1, Duration.ofMinutes(1));
        new FixedWindowLimiter(config, store, Clock.fixed(START, ZoneOffset.UTC)).tryAcquire("a");

        Clock later = Clock.fixed(START.plus(Duration.ofMinutes(1)), ZoneOffset.UTC);
        assertTrue(new FixedWindowLimiter(config, store, later).tryAcquire("a"));
    }

    @Test
    void constructor_config_zeroLimit_throws() {
        assertThrows(IllegalArgumentException.class, () -> new LimitConfig(0, Duration.ofMinutes(1)));
    }
}
