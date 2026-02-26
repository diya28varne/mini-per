package mazesimulator.algorithms.pathfinding;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.model.PathResult;
import mazesimulator.utils.SimulationController;

import java.util.*;

/**
 * A* search algorithm using Manhattan distance as the heuristic.
 */
public class AStar extends AbstractPathfindingAlgorithm {

    private static class Node {
        final Cell cell;
        final double g; // cost so far
        final double f; // g + h

        Node(Cell cell, double g, double f) {
            this.cell = cell;
            this.g = g;
            this.f = f;
        }
    }

    @Override
    public String getName() {
        return "A* Search";
    }

    @Override
    public PathResult findPath(Maze maze, Cell start, Cell end, SimulationController controller) {
        long startTime = System.nanoTime();

        Map<Cell, Double> gScore = new HashMap<>();
        Map<Cell, Cell> parent = new HashMap<>();
        Set<Cell> closedSet = new HashSet<>();

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));

        gScore.put(start, 0.0);
        double h = heuristic(start, end);
        openSet.add(new Node(start, 0.0, h));

        int visitedCount = 0;

        while (!openSet.isEmpty()) {
            if (controller.isCancelled()) {
                throw new SimulationController.SimulationCancelledException();
            }

            Node node = openSet.poll();
            Cell current = node.cell;

            if (closedSet.contains(current)) {
                continue;
            }

            closedSet.add(current);
            visitedCount++;

            if (current == end) {
                List<Cell> path = buildPathAndAnimate(maze, start, end, parent, controller);
                double totalCost = gScore.getOrDefault(end, Double.POSITIVE_INFINITY);
                long endTime = System.nanoTime();
                return new PathResult(true, path, visitedCount, totalCost, endTime - startTime);
            }

            for (Cell neighbor : getNeighbors(maze, current)) {
                if (closedSet.contains(neighbor)) {
                    continue;
                }
                int traversalCost = neighbor.getTraversalCost();
                if (traversalCost == Integer.MAX_VALUE) {
                    continue; // wall
                }
                double tentativeG = gScore.get(current) + traversalCost;
                double existingG = gScore.getOrDefault(neighbor, Double.POSITIVE_INFINITY);
                if (tentativeG < existingG) {
                    gScore.put(neighbor, tentativeG);
                    parent.put(neighbor, current);
                    double f = tentativeG + heuristic(neighbor, end);
                    openSet.add(new Node(neighbor, tentativeG, f));
                    maze.markVisited(neighbor);
                    controller.waitForNextStep();
                }
            }
        }

        return buildNoPathResult(startTime, visitedCount);
    }
}

