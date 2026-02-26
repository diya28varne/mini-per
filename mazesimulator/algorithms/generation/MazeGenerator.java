package mazesimulator.algorithms.generation;

import mazesimulator.model.Maze;
import mazesimulator.utils.SimulationController;

/**
 * Strategy interface for all maze generation algorithms.
 */
public interface MazeGenerator {

    String getName();

    /**
     * Generate a maze in-place on the given model.
     *
     * @param maze                 maze model to modify
     * @param simulationController controls speed, pause/resume, and cancellation
     */
    void generate(Maze maze, SimulationController simulationController);
}

