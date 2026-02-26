package mazesimulator.algorithms.generation;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.utils.SimulationController;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Randomized Prim's algorithm for maze generation.
 */
public class PrimsAlgorithm implements MazeGenerator {

    private static class Edge {
        final int wallRow;
        final int wallCol;
        final int nextRow;
        final int nextCol;

        Edge(int wallRow, int wallCol, int nextRow, int nextCol) {
            this.wallRow = wallRow;
            this.wallCol = wallCol;
            this.nextRow = nextRow;
            this.nextCol = nextCol;
        }
    }

    private final Random random = new Random();

    @Override
    public String getName() {
        return "Prim's Algorithm";
    }

    @Override
    public void generate(Maze maze, SimulationController controller) {
        int rows = maze.getRows();
        int cols = maze.getCols();

        // Fill with walls.
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                maze.setCellType(r, c, Cell.CellType.WALL);
            }
        }

        int startRow = random.nextInt(rows / 2) * 2;
        int startCol = random.nextInt(cols / 2) * 2;

        maze.setCellType(startRow, startCol, Cell.CellType.EMPTY);

        List<Edge> frontier = new ArrayList<>();
        addFrontierEdges(maze, startRow, startCol, frontier);

        while (!frontier.isEmpty()) {
            if (controller.isCancelled()) {
                throw new SimulationController.SimulationCancelledException();
            }

            int index = random.nextInt(frontier.size());
            Edge edge = frontier.remove(index);

            if (isWall(maze, edge.nextRow, edge.nextCol)) {
                maze.setCellType(edge.wallRow, edge.wallCol, Cell.CellType.EMPTY);
                maze.setCellType(edge.nextRow, edge.nextCol, Cell.CellType.EMPTY);
                controller.waitForNextStep();
                addFrontierEdges(maze, edge.nextRow, edge.nextCol, frontier);
            }
        }

        // Keep start/end cells carved.
        Cell end = maze.getEndCell();
        maze.setCellType(end.getRow(), end.getCol(), Cell.CellType.END);
        Cell start = maze.getStartCell();
        maze.setCellType(start.getRow(), start.getCol(), Cell.CellType.START);
    }

    private void addFrontierEdges(Maze maze, int row, int col, List<Edge> frontier) {
        int[][] dirs = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};
        for (int[] d : dirs) {
            int nr = row + d[0];
            int nc = col + d[1];
            int wallRow = row + d[0] / 2;
            int wallCol = col + d[1] / 2;
            if (isInside(maze, nr, nc) && isWall(maze, nr, nc)) {
                frontier.add(new Edge(wallRow, wallCol, nr, nc));
            }
        }
    }

    private boolean isInside(Maze maze, int r, int c) {
        return r >= 0 && c >= 0 && r < maze.getRows() && c < maze.getCols();
    }

    private boolean isWall(Maze maze, int r, int c) {
        Cell cell = maze.getCell(r, c);
        return cell != null && cell.getType() == Cell.CellType.WALL;
    }
}

