package mazesimulator.utils;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Controls simulation speed and flow (pause/resume/step).
 * <p>
 * Algorithms depend only on this abstraction, keeping them UI-agnostic.
 */
public class SimulationController {

    private final AtomicInteger speedMultiplier = new AtomicInteger(1); // 1x-10x
    private final AtomicBoolean paused = new AtomicBoolean(false);
    private final AtomicBoolean singleStepRequested = new AtomicBoolean(false);
    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    // base delay in ms between steps at 1x speed
    private final int baseDelayMillis;

    public SimulationController(int baseDelayMillis) {
        this.baseDelayMillis = baseDelayMillis;
    }

    public void setSpeedMultiplier(int multiplier) {
        if (multiplier < 1) multiplier = 1;
        if (multiplier > 10) multiplier = 10;
        speedMultiplier.set(multiplier);
    }

    public int getSpeedMultiplier() {
        return speedMultiplier.get();
    }

    public void pause() {
        paused.set(true);
    }

    public void resume() {
        paused.set(false);
        singleStepRequested.set(false);
    }

    public void requestSingleStep() {
        singleStepRequested.set(true);
        paused.set(true);
    }

    public void cancel() {
        cancelled.set(true);
    }

    public boolean isCancelled() {
        return cancelled.get();
    }

    /**
     * Called by algorithms at each visual step to respect speed / pause controls.
     */
    public void waitForNextStep() {
        if (cancelled.get()) {
            throw new SimulationCancelledException();
        }

        try {
            // Handle pause / single-step
            while (paused.get() && !singleStepRequested.get()) {
                if (cancelled.get()) {
                    throw new SimulationCancelledException();
                }
                Thread.sleep(20);
            }

            if (singleStepRequested.get()) {
                singleStepRequested.set(false);
            } else {
                int delay = baseDelayMillis / Math.max(1, speedMultiplier.get());
                if (delay > 0) {
                    Thread.sleep(delay);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SimulationCancelledException();
        }
    }

    public static class SimulationCancelledException extends RuntimeException {
    }
}

