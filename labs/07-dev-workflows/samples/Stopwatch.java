package dev.nerezo.lab.demo;

public class Stopwatch {
    private final long started;
    private final int precision;

    public Stopwatch(long offset, int precision) {
        this.started = System.currentTimeMillis() + offset;
        this.precision = precision;
    }

    public long elapsed() {
        return (System.currentTimeMillis() - started) / precision;
    }
}
