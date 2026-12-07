package io.github.sajuu730.connect.common;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/** Immutable retry policy with capped exponential backoff and optional jitter. */
public record RetryPolicy(int maxAttempts, Duration initialDelay, Duration maxDelay, double jitter) {
    public RetryPolicy {
        if (maxAttempts < 1) throw new IllegalArgumentException("maxAttempts must be >= 1");
        Objects.requireNonNull(initialDelay, "initialDelay");
        Objects.requireNonNull(maxDelay, "maxDelay");
        if (initialDelay.isNegative() || maxDelay.isNegative() || maxDelay.compareTo(initialDelay) < 0)
            throw new IllegalArgumentException("delays must be non-negative and maxDelay >= initialDelay");
        if (!Double.isFinite(jitter) || jitter < 0.0 || jitter > 1.0) throw new IllegalArgumentException("jitter must be between 0 and 1");
    }

    public Duration delayBeforeAttempt(int failedAttempt) {
        if (failedAttempt < 1) throw new IllegalArgumentException("failedAttempt must be >= 1");
        long initial = saturatedMillis(initialDelay);
        long cap = saturatedMillis(maxDelay);
        long exponential;
        int shift = failedAttempt - 1;
        if (initial == 0) exponential = 0;
        else if (shift >= 63 || initial > (Long.MAX_VALUE >> shift)) exponential = Long.MAX_VALUE;
        else exponential = initial << shift;
        long bounded = Math.min(exponential, cap);
        if (bounded == 0 || jitter == 0) return Duration.ofMillis(bounded);
        double factor = 1.0 + ThreadLocalRandom.current().nextDouble(-1.0, 1.0) * jitter;
        return Duration.ofMillis(Math.max(0, Math.min(cap, (long) (bounded * factor))));
    }
    private static long saturatedMillis(Duration duration) {
        try { return duration.toMillis(); }
        catch (ArithmeticException ex) { return Long.MAX_VALUE; }
    }
}
