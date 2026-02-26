package mazesimulator.algorithms.pathfinding;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.model.PathResult;
import mazesimulator.utils.SimulationController;

import java.util.*;

/**
 * Base class providing shared utilities for grid-based pathfinding.
 */
public abstract class AbstractPathfindingAlgorithm implements PathfindingAlgorithm {

    protected static final int[][] DIRECTIONS = {
            {-1, 0}, // up
            {1, 0},  // down
            {0, -1}, // left
            {0, 1}   // right
    };

    protected List<Cell> getNeighbors(Maze maze, Cell cell) {
        List<Cell> neighbors = new ArrayList<>(4);
        for (int[] d : DIRECTIONS) {
            int nr = cell.getRow() + d[0];
            int nc = cell.getCol() + d[1];
            Cell neighbor = maze.getCell(nr, nc);
            if (neighbor != null && neighbor.getType() != Cell.CellType.WALL) {
                neighbors.add(neighbor);
            }
        }
        return neighbors;
    }

    protected double heuristic(Cell a, Cell b) {
        return Math.abs(a.getRow() - b.getRow()) + Math.abs(a.getCol() - b.getCol());
    }

    /**
     * Reconstructs the path using the parent map and animates it on the maze.
     */
    protected List<Cell> buildPathAndAnimate(Maze maze,
                                             Cell start,
                                             Cell end,
                                             Map<Cell, Cell> parent,
                                             SimulationController controller) {
        List<Cell> path = new ArrayList<>();
        Cell current = end;
        while (current != null && current != start) {
            path.add(current);
            maze.markPath(current);
            controller.waitForNextStep();
            current = parent.get(current);
        }
        Collections.reverse(path);
        return path;
    }

    protected PathResult buildNoPathResult(long startTimeNanos, int visitedCount) {
        long end = System.nanoTime();
        return new PathResult(false, Collections.emptyList(), visitedCount, 0.0, end - startTimeNanos);
    }
}

