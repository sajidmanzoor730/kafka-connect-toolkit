package io.github.sajuu730.connect.common;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class RetryPolicyTest {
    @Test void exponentialDelayIsCapped() {
        var policy = new RetryPolicy(5, Duration.ofMillis(100), Duration.ofMillis(500), 0);
        assertEquals(Duration.ofMillis(100), policy.delayBeforeAttempt(1));
        assertEquals(Duration.ofMillis(200), policy.delayBeforeAttempt(2));
        assertEquals(Duration.ofMillis(400), policy.delayBeforeAttempt(3));
        assertEquals(Duration.ofMillis(500), policy.delayBeforeAttempt(4));
    }
    @Test void rejectsInvalidConfiguration() {
        assertThrows(IllegalArgumentException.class,
            () -> new RetryPolicy(0, Duration.ZERO, Duration.ZERO, 0));
    }
    @Test void rejectsNonFiniteAndOutOfRangeJitter() {
        for (double jitter : new double[] {Double.NaN, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY, -0.01, 1.01}) {
            assertThrows(IllegalArgumentException.class,
                () -> new RetryPolicy(3, Duration.ofMillis(100), Duration.ofSeconds(1), jitter));
        }
        for (double jitter : new double[] {0.0, 1.0}) {
            assertDoesNotThrow(
                () -> new RetryPolicy(3, Duration.ofMillis(100), Duration.ofSeconds(1), jitter));
        }
    }
    @Test void tinyPositiveJitterDoesNotCollapseRandomBounds() {
        var policy = new RetryPolicy(3, Duration.ofMillis(100), Duration.ofSeconds(1), Double.MIN_VALUE);
        assertEquals(Duration.ofMillis(100), policy.delayBeforeAttempt(1));
        assertEquals(Duration.ofMillis(200), policy.delayBeforeAttempt(2));
    }
    @Test void jitterNeverExceedsDelayCap() {
        var policy = new RetryPolicy(5, Duration.ofMillis(100), Duration.ofMillis(500), 1.0);
        for (int i = 0; i < 100; i++) {
            var delay = policy.delayBeforeAttempt(4);
            assertFalse(delay.isNegative());
            assertTrue(delay.compareTo(Duration.ofMillis(500)) <= 0);
        }
    }
    @Test void zeroDelayAndInvalidAttempt() {
        var policy = new RetryPolicy(2, Duration.ZERO, Duration.ZERO, 0.5);
        assertEquals(Duration.ZERO, policy.delayBeforeAttempt(1));
        assertThrows(IllegalArgumentException.class, () -> policy.delayBeforeAttempt(0));
    }
    @Test void backoffContinuesBeyondThirtyDoublings() {
        var policy = new RetryPolicy(100, Duration.ofMillis(1), Duration.ofMillis(Long.MAX_VALUE), 0);
        assertEquals(Duration.ofMillis(1L << 31), policy.delayBeforeAttempt(32));
        assertEquals(Duration.ofMillis(1L << 62), policy.delayBeforeAttempt(63));
        assertEquals(Duration.ofMillis(Long.MAX_VALUE), policy.delayBeforeAttempt(64));
        assertEquals(Duration.ofMillis(Long.MAX_VALUE), policy.delayBeforeAttempt(Integer.MAX_VALUE));
    }

    @Test void hugeDurationsSaturateAndZeroRemainsZero() {
        var huge = Duration.ofSeconds(Long.MAX_VALUE);
        assertEquals(Duration.ofMillis(Long.MAX_VALUE),
            new RetryPolicy(2, huge, huge, 0).delayBeforeAttempt(1));
        assertEquals(Duration.ZERO,
            new RetryPolicy(100, Duration.ZERO, huge, 0).delayBeforeAttempt(Integer.MAX_VALUE));
    }
}
