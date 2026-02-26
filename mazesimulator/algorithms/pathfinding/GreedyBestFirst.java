package mazesimulator.algorithms.pathfinding;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.model.PathResult;
import mazesimulator.utils.SimulationController;

import java.util.*;

/**
 * Greedy Best-First Search using only the heuristic (no g-cost).
 */
public class GreedyBestFirst extends AbstractPathfindingAlgorithm {

    private static class Node {
        final Cell cell;
        final double h;

        Node(Cell cell, double h) {
            this.cell = cell;
            this.h = h;
        }
    }

    @Override
    public String getName() {
        return "Greedy Best-First Search";
    }

    @Override
    public PathResult findPath(Maze maze, Cell start, Cell end, SimulationController controller) {
        long startTime = System.nanoTime();

        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(n -> n.h));
        Map<Cell, Cell> parent = new HashMap<>();
        Set<Cell> visited = new HashSet<>();

        open.add(new Node(start, heuristic(start, end)));
        visited.add(start);

        int visitedCount = 0;

        while (!open.isEmpty()) {
            if (controller.isCancelled()) {
                throw new SimulationController.SimulationCancelledException();
            }

            Node node = open.poll();
            Cell current = node.cell;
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
                    open.add(new Node(neighbor, heuristic(neighbor, end)));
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

