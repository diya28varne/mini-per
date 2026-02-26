package mazesimulator.model;

import java.util.Collections;
import java.util.List;

/**
 * Immutable result object returned by all pathfinding algorithms.
 */
public final class PathResult {

    private final boolean pathFound;
    private final List<Cell> path;
    private final int visitedNodes;
    private final double totalCost;
    private final long executionTimeNanos;

    public PathResult(boolean pathFound,
                      List<Cell> path,
                      int visitedNodes,
                      double totalCost,
                      long executionTimeNanos) {
        this.pathFound = pathFound;
        this.path = path == null ? Collections.emptyList() : Collections.unmodifiableList(path);
        this.visitedNodes = visitedNodes;
        this.totalCost = totalCost;
        this.executionTimeNanos = executionTimeNanos;
    }

    public boolean isPathFound() {
        return pathFound;
    }

    public List<Cell> getPath() {
        return path;
    }

    public int getVisitedNodes() {
        return visitedNodes;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    /**
     * Simple efficiency metric: shorter paths and fewer visits are better.
     */
    public double getEfficiencyRatio() {
        if (!pathFound || visitedNodes == 0) {
            return 0.0;
        }
        return (double) path.size() / visitedNodes;
    }
}

