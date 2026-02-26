package mazesimulator.algorithms.pathfinding;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.model.PathResult;
import mazesimulator.utils.SimulationController;

import java.util.*;

/**
 * Depth-First Search on the grid.
 */
public class DFS extends AbstractPathfindingAlgorithm {

    @Override
    public String getName() {
        return "Depth-First Search (DFS)";
    }

    @Override
    public PathResult findPath(Maze maze, Cell start, Cell end, SimulationController controller) {
        long startTime = System.nanoTime();

        Deque<Cell> stack = new ArrayDeque<>();
        Map<Cell, Cell> parent = new HashMap<>();
        Set<Cell> visited = new HashSet<>();

        stack.push(start);
        visited.add(start);

        int visitedCount = 0;

        while (!stack.isEmpty()) {
            if (controller.isCancelled()) {
                throw new SimulationController.SimulationCancelledException();
            }

            Cell current = stack.pop();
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
                    stack.push(neighbor);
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

