package dev.nerezo.lab.ratelimit;

import java.time.Duration;

/**
 * How many requests one key may make in one window.
 *
 * @param limit  requests allowed per window
 * @param window length of a window
 */
public record LimitConfig(int limit, Duration window) {

    /** Validates the limit and window. */
    public LimitConfig {
        if (limit < 1) {
            throw new IllegalArgumentException("limit must be positive");
        }
        if (window == null || window.isNegative() || window.isZero()) {
            throw new IllegalArgumentException("window must be positive");
        }
    }
}
