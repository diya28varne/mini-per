package mazesimulator.ui;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.model.MazeObserver;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Renders the maze grid and handles interactive editing.
 */
public class GridPanel extends JPanel implements MazeObserver {

    private final Maze maze;
    private final int cellSize;

    public GridPanel(Maze maze, int cellSize) {
        this.maze = maze;
        this.cellSize = cellSize;
        this.maze.addObserver(this);
        setPreferredSize(new Dimension(maze.getCols() * cellSize, maze.getRows() * cellSize));
        setBackground(new Color(15, 15, 20));
        setDoubleBuffered(true);

        MouseAdapter mouseHandler = new MouseAdapter() {
            private boolean dragging = false;

            @Override
            public void mousePressed(MouseEvent e) {
                handleMouse(e);
                dragging = true;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragging) {
                    handleMouse(e);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragging = false;
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    private void handleMouse(MouseEvent e) {
        int col = e.getX() / cellSize;
        int row = e.getY() / cellSize;
        Cell cell = maze.getCell(row, col);
        if (cell == null) return;

        if (SwingUtilities.isLeftMouseButton(e)) {
            if (e.isShiftDown()) {
                maze.setStartCell(row, col);
            } else if (e.isControlDown()) {
                maze.setEndCell(row, col);
            } else {
                maze.toggleWall(row, col);
            }
        } else if (SwingUtilities.isRightMouseButton(e)) {
            // Cycle terrain weights: NORMAL -> SAND -> WATER -> NORMAL
            Cell.TerrainType t = cell.getTerrain();
            Cell.TerrainType next;
            switch (t) {
                case NORMAL:
                    next = Cell.TerrainType.SAND;
                    break;
                case SAND:
                    next = Cell.TerrainType.WATER;
                    break;
                case WATER:
                default:
                    next = Cell.TerrainType.NORMAL;
            }
            maze.setTerrain(row, col, next);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (int r = 0; r < maze.getRows(); r++) {
                for (int c = 0; c < maze.getCols(); c++) {
                    Cell cell = maze.getCell(r, c);
                    if (cell == null) continue;
                    Color fill = getColorForCell(cell);
                    g2.setColor(fill);
                    int x = c * cellSize;
                    int y = r * cellSize;
                    g2.fillRect(x, y, cellSize, cellSize);
                    g2.setColor(new Color(50, 50, 60));
                    g2.drawRect(x, y, cellSize, cellSize);
                }
            }
        } finally {
            g2.dispose();
        }
    }

    private Color getColorForCell(Cell cell) {
        switch (cell.getType()) {
            case WALL:
                return new Color(20, 20, 25);
            case START:
                return new Color(80, 200, 120);
            case END:
                return new Color(220, 70, 60);
            case PATH:
                return new Color(38, 139, 210);
            case VISITED:
                return new Color(88, 110, 117);
            case EMPTY:
            default:
                return cell.getTerrain().getBaseColor();
        }
    }

    @Override
    public void onCellUpdated(Cell cell) {
        SwingUtilities.invokeLater(this::repaint);
    }

    @Override
    public void onMazeReset(Maze maze) {
        SwingUtilities.invokeLater(this::repaint);
    }
}

