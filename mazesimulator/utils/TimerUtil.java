package mazesimulator.utils;

/**
 * Small helper for timing operations when a full PerformanceTracker is not needed.
 */
public final class TimerUtil {

    private TimerUtil() {
    }

    public static long nowNanos() {
        return System.nanoTime();
    }

    public static long elapsedMillis(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000L;
    }
}

