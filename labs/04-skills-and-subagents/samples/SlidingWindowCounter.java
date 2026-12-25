package dev.nerezo.lab.ratelimiter;

import java.util.ArrayDeque;
import java.util.Deque;

public class SlidingWindowCounter {
    private final int limit;
    private final long windowMillis;
    private final Deque<Long> hits = new ArrayDeque<>();

    public SlidingWindowCounter(int limit, long windowMillis) {
        this.limit = limit;
        this.windowMillis = windowMillis;
    }

    public boolean tryAcquire() {
        long now = System.currentTimeMillis();
        while (!hits.isEmpty() && hits.peekFirst() <= now - windowMillis) {
            hits.pollFirst();
        }
        if (hits.size() < limit) {
            hits.addLast(now);
            return true;
        }
        return false;
    }
}
