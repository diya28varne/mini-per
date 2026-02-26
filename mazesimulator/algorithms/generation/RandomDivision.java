package mazesimulator.algorithms.generation;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.utils.SimulationController;

import java.util.Random;

/**
 * Recursive division maze generation.
 */
public class RandomDivision implements MazeGenerator {

    private final Random random = new Random();

    @Override
    public String getName() {
        return "Random Division";
    }

    @Override
    public void generate(Maze maze, SimulationController controller) {
        int rows = maze.getRows();
        int cols = maze.getCols();

        // Start from empty grid, then divide with walls.
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                maze.setCellType(r, c, Cell.CellType.EMPTY);
            }
        }

        divide(maze, controller, 0, 0, cols, rows);

        // Ensure start/end are carved.
        Cell start = maze.getStartCell();
        maze.setCellType(start.getRow(), start.getCol(), Cell.CellType.START);
        Cell end = maze.getEndCell();
        maze.setCellType(end.getRow(), end.getCol(), Cell.CellType.END);
    }

    private void divide(Maze maze, SimulationController controller,
                        int x, int y, int width, int height) {
        if (width <= 2 || height <= 2) {
            return;
        }

        boolean horizontal = width < height;

        if (horizontal) {
            int wallY = y + 1 + random.nextInt((height - 2) / 2) * 2;
            int passageX = x + random.nextInt(width / 2) * 2;
            for (int i = x; i < x + width; i++) {
                if (i == passageX) continue;
                maze.setCellType(wallY, i, Cell.CellType.WALL);
                controller.waitForNextStep();
            }
            divide(maze, controller, x, y, width, wallY - y);
            divide(maze, controller, x, wallY + 1, width, y + height - wallY - 1);
        } else {
            int wallX = x + 1 + random.nextInt((width - 2) / 2) * 2;
            int passageY = y + random.nextInt(height / 2) * 2;
            for (int i = y; i < y + height; i++) {
                if (i == passageY) continue;
                maze.setCellType(i, wallX, Cell.CellType.WALL);
                controller.waitForNextStep();
            }
            divide(maze, controller, x, y, wallX - x, height);
            divide(maze, controller, wallX + 1, y, x + width - wallX - 1, height);
        }
    }
}

