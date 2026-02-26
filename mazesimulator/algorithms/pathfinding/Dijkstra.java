package mazesimulator.algorithms.pathfinding;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.model.PathResult;
import mazesimulator.utils.SimulationController;

import java.util.*;

/**
 * Dijkstra's algorithm for weighted shortest paths.
 */
public class Dijkstra extends AbstractPathfindingAlgorithm {

    private static class Node {
        final Cell cell;
        final double cost;

        Node(Cell cell, double cost) {
            this.cell = cell;
            this.cost = cost;
        }
    }

    @Override
    public String getName() {
        return "Dijkstra";
    }

    @Override
    public PathResult findPath(Maze maze, Cell start, Cell end, SimulationController controller) {
        long startTime = System.nanoTime();

        Map<Cell, Double> distance = new HashMap<>();
        Map<Cell, Cell> parent = new HashMap<>();
        Set<Cell> visited = new HashSet<>();

        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingDouble(n -> n.cost));

        distance.put(start, 0.0);
        queue.add(new Node(start, 0.0));

        int visitedCount = 0;

        while (!queue.isEmpty()) {
            if (controller.isCancelled()) {
                throw new SimulationController.SimulationCancelledException();
            }

            Node node = queue.poll();
            Cell current = node.cell;

            if (visited.contains(current)) {
                continue;
            }

            visited.add(current);
            visitedCount++;

            if (current == end) {
                List<Cell> path = buildPathAndAnimate(maze, start, end, parent, controller);
                double totalCost = distance.getOrDefault(end, Double.POSITIVE_INFINITY);
                long endTime = System.nanoTime();
                return new PathResult(true, path, visitedCount, totalCost, endTime - startTime);
            }

            for (Cell neighbor : getNeighbors(maze, current)) {
                if (visited.contains(neighbor)) {
                    continue;
                }
                int traversalCost = neighbor.getTraversalCost();
                if (traversalCost == Integer.MAX_VALUE) {
                    continue; // wall
                }
                double newCost = distance.get(current) + traversalCost;
                double existing = distance.getOrDefault(neighbor, Double.POSITIVE_INFINITY);
                if (newCost < existing) {
                    distance.put(neighbor, newCost);
                    parent.put(neighbor, current);
                    queue.add(new Node(neighbor, newCost));
                    maze.markVisited(neighbor);
                    controller.waitForNextStep();
                }
            }
        }

        return buildNoPathResult(startTime, visitedCount);
    }
}

