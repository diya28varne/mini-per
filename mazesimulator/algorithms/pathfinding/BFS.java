package mazesimulator.algorithms.pathfinding;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.model.PathResult;
import mazesimulator.utils.SimulationController;

import java.util.*;

/**
 * Breadth-First Search on an unweighted grid.
 */
public class BFS extends AbstractPathfindingAlgorithm {

    @Override
    public String getName() {
        return "Breadth-First Search (BFS)";
    }

    @Override
    public PathResult findPath(Maze maze, Cell start, Cell end, SimulationController controller) {
        long startTime = System.nanoTime();

        Queue<Cell> queue = new ArrayDeque<>();
        Map<Cell, Cell> parent = new HashMap<>();
        Set<Cell> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        int visitedCount = 0;

        while (!queue.isEmpty()) {
            if (controller.isCancelled()) {
                throw new SimulationController.SimulationCancelledException();
            }

            Cell current = queue.poll();
            visitedCount++;

            if (current == end) {
                List<Cell> path = buildPathAndAnimate(maze, start, end, parent, controller);
                double totalCost = computeTotalCost(path);
                long endTime = System.nanoTime();
                return new PathResult(true, path, visitedCount, totalCost, endTime - startTime);
            }

            for (Cell neighbor : getNeighbors(maze, current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    maze.markVisited(neighbor);
                    controller.waitForNextStep();
                    queue.add(neighbor);
                }
            }
        }

        return buildNoPathResult(startTime, visitedCount);
    }

    private double computeTotalCost(List<Cell> path) {
        double cost = 0.0;
        for (Cell cell : path) {
            cost += cell.getTraversalCost();
        }
        return cost;
    }
}

