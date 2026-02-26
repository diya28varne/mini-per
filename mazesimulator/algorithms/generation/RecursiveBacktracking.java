package mazesimulator.algorithms.generation;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.utils.SimulationController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Classic recursive backtracking maze generator (depth-first carving).
 */
public class RecursiveBacktracking implements MazeGenerator {

    private final Random random = new Random();

    @Override
    public String getName() {
        return "Recursive Backtracking";
    }

    @Override
    public void generate(Maze maze, SimulationController controller) {
        int rows = maze.getRows();
        int cols = maze.getCols();

        // Start from a grid of walls.
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                maze.setCellType(r, c, Cell.CellType.WALL);
            }
        }

        // Ensure start/end stay carved.
        Cell start = maze.getStartCell();
        Cell end = maze.getEndCell();

        carveFrom(maze, start.getRow(), start.getCol(), controller);

        // Make sure end is reachable: carve it if needed.
        maze.setCellType(end.getRow(), end.getCol(), Cell.CellType.END);
    }

    private void carveFrom(Maze maze, int row, int col, SimulationController controller) {
        maze.setCellType(row, col, Cell.CellType.EMPTY);
        controller.waitForNextStep();

        List<int[]> directions = new ArrayList<>();
        directions.add(new int[]{-2, 0});
        directions.add(new int[]{2, 0});
        directions.add(new int[]{0, -2});
        directions.add(new int[]{0, 2});

        Collections.shuffle(directions, random);

        for (int[] dir : directions) {
            if (controller.isCancelled()) {
                throw new SimulationController.SimulationCancelledException();
            }

            int nr = row + dir[0];
            int nc = col + dir[1];

            if (isInside(maze, nr, nc) && isWall(maze, nr, nc)) {
                int wallRow = row + dir[0] / 2;
                int wallCol = col + dir[1] / 2;

                maze.setCellType(wallRow, wallCol, Cell.CellType.EMPTY);
                controller.waitForNextStep();

                carveFrom(maze, nr, nc, controller);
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

