package mazesimulator.utils;

import mazesimulator.model.PathResult;

/**
 * Tracks execution statistics for algorithms.
 */
public class PerformanceTracker {

    private long startNanos;
    private long endNanos;
    private boolean success;
    private boolean cancelled;
    private Throwable error;
    private PathResult lastPathResult;

    public void start() {
        startNanos = System.nanoTime();
        endNanos = 0L;
        success = false;
        cancelled = false;
        error = null;
        lastPathResult = null;
    }

    public void stopSuccess() {
        endNanos = System.nanoTime();
        success = true;
    }

    public void stopSuccess(PathResult result) {
        stopSuccess();
        this.lastPathResult = result;
    }

    public void stopCancelled() {
        endNanos = System.nanoTime();
        cancelled = true;
    }

    public void stopError(Throwable error) {
        endNanos = System.nanoTime();
        this.error = error;
    }

    public long getElapsedMillis() {
        if (endNanos == 0L) return 0L;
        return (endNanos - startNanos) / 1_000_000L;
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public Throwable getError() {
        return error;
    }

    public PathResult getLastPathResult() {
        return lastPathResult;
    }
}

