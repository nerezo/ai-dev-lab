package dev.nerezo.lab.ratelimit;

/** Decides whether one more request for a key is allowed now. */
public interface RateLimiter {

    /**
     * Counts one request for the key and says whether it is within the limit.
     *
     * @param key who is asking, for example an API key
     * @return true when the request is allowed
     */
    boolean tryAcquire(String key);
}
