package mazesimulator.controller;

import mazesimulator.algorithms.generation.MazeGenerator;
import mazesimulator.algorithms.pathfinding.PathfindingAlgorithm;
import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.model.PathResult;
import mazesimulator.utils.PerformanceTracker;
import mazesimulator.utils.SimulationController;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Central controller in an MVC architecture.
 * <p>
 * - Owns the maze model and selected strategies
 * - Provides a UI-friendly API (no Swing types leaked back)
 * - Runs algorithms on a background executor to avoid blocking the EDT
 */
public class MazeController {

    private final Maze maze;

    private volatile MazeGenerator currentGenerator;
    private volatile PathfindingAlgorithm currentPathfinder;

    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private volatile Future<?> currentTask;

    private final SimulationController simulationController;
    private final PerformanceTracker performanceTracker = new PerformanceTracker();

    public MazeController(Maze maze, SimulationController simulationController) {
        this.maze = Objects.requireNonNull(maze, "maze");
        this.simulationController = Objects.requireNonNull(simulationController, "simulationController");
    }

    public Maze getMaze() {
        return maze;
    }

    public void setGenerator(MazeGenerator generator) {
        this.currentGenerator = generator;
    }

    public void setPathfinder(PathfindingAlgorithm algorithm) {
        this.currentPathfinder = algorithm;
    }

    public SimulationController getSimulationController() {
        return simulationController;
    }

    public PerformanceTracker getPerformanceTracker() {
        return performanceTracker;
    }

    public synchronized void cancelCurrentTask() {
        if (currentTask != null) {
            simulationController.cancel();
            currentTask.cancel(true);
        }
    }

    public synchronized void generateMazeAsync() {
        cancelCurrentTask();
        MazeGenerator generator = currentGenerator;
        if (generator == null) {
            return;
        }
        simulationController.resume();
        currentTask = executor.submit(() -> {
            performanceTracker.start();
            try {
                maze.clearPathAndVisited();
                generator.generate(maze, simulationController);
                performanceTracker.stopSuccess();
            } catch (SimulationController.SimulationCancelledException ex) {
                performanceTracker.stopCancelled();
            } catch (Exception ex) {
                performanceTracker.stopError(ex);
            }
        });
    }

    public synchronized void findPathAsync(PathResultListener listener) {
        cancelCurrentTask();
        PathfindingAlgorithm algorithm = currentPathfinder;
        if (algorithm == null) {
            return;
        }
        simulationController.resume();
        currentTask = executor.submit(() -> {
            performanceTracker.start();
            PathResult result = null;
            try {
                maze.clearPathAndVisited();
                result = algorithm.findPath(
                        maze,
                        maze.getStartCell(),
                        maze.getEndCell(),
                        simulationController
                );
                performanceTracker.stopSuccess(result);
            } catch (SimulationController.SimulationCancelledException ex) {
                performanceTracker.stopCancelled();
            } catch (Exception ex) {
                performanceTracker.stopError(ex);
            }
            if (listener != null && result != null) {
                listener.onPathCompleted(result);
            }
        });
    }

    public void shutdown() {
        executor.shutdownNow();
    }

    public interface PathResultListener {
        void onPathCompleted(PathResult result);
    }
}

