package mazesimulator.algorithms.pathfinding;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.model.PathResult;
import mazesimulator.utils.SimulationController;

/**
 * Strategy interface for all pathfinding algorithms.
 * <p>
 * Implementations must be completely independent of any UI toolkit.
 */
public interface PathfindingAlgorithm {

    String getName();

    /**
     * Compute a path from start to end on the given maze.
     *
     * @param maze                maze model to operate on
     * @param start               start cell
     * @param end                 end cell
     * @param simulationController controls speed, pause/resume, and cancellation
     * @return PathResult with statistics and path
     */
    PathResult findPath(Maze maze,
                        Cell start,
                        Cell end,
                        SimulationController simulationController);
}

