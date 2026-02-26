package mazesimulator.model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Core maze model holding the grid and notifying observers of changes.
 * <p>
 * This class is thread-safe to allow background algorithms to update the maze
 * while the UI reads from it for rendering.
 */
public class Maze {

    private final int rows;
    private final int cols;
    private final GridType gridType;

    private final Cell[][] cells;

    private volatile Cell startCell;
    private volatile Cell endCell;

    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final List<MazeObserver> observers = new ArrayList<>();

    public Maze(int rows, int cols, GridType gridType) {
        this.rows = rows;
        this.cols = cols;
        this.gridType = gridType;
        this.cells = new Cell[rows][cols];

        initialize(GridType.RECTANGULAR);
    }

    private void initialize(GridType gridType) {
        lock.writeLock().lock();
        try {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    cells[r][c] = new Cell(
                            r,
                            c,
                            Cell.CellType.EMPTY,
                            Cell.TerrainType.NORMAL
                    );
                }
            }
            startCell = cells[0][0];
            endCell = cells[rows - 1][cols - 1];
            startCell.setType(Cell.CellType.START);
            endCell.setType(Cell.CellType.END);
        } finally {
            lock.writeLock().unlock();
        }
        notifyMazeReset();
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public GridType getGridType() {
        return gridType;
    }

    public void addObserver(MazeObserver observer) {
        synchronized (observers) {
            observers.add(observer);
        }
    }

    public void removeObserver(MazeObserver observer) {
        synchronized (observers) {
            observers.remove(observer);
        }
    }

    private void notifyCellChanged(Cell cell) {
        List<MazeObserver> snapshot;
        synchronized (observers) {
            snapshot = new ArrayList<>(observers);
        }
        for (MazeObserver observer : snapshot) {
            observer.onCellUpdated(cell);
        }
    }

    private void notifyMazeReset() {
        List<MazeObserver> snapshot;
        synchronized (observers) {
            snapshot = new ArrayList<>(observers);
        }
        for (MazeObserver observer : snapshot) {
            observer.onMazeReset(this);
        }
    }

    public Cell getCell(int row, int col) {
        lock.readLock().lock();
        try {
            if (row < 0 || col < 0 || row >= rows || col >= cols) {
                return null;
            }
            return cells[row][col];
        } finally {
            lock.readLock().unlock();
        }
    }

    public Cell[][] snapshotCells() {
        lock.readLock().lock();
        try {
            Cell[][] copy = new Cell[rows][cols];
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    copy[r][c] = cells[r][c];
                }
            }
            return copy;
        } finally {
            lock.readLock().unlock();
        }
    }

    public Cell getStartCell() {
        return startCell;
    }

    public Cell getEndCell() {
        return endCell;
    }

    public void setStartCell(int row, int col) {
        lock.writeLock().lock();
        try {
            if (startCell != null) {
                startCell.setType(Cell.CellType.EMPTY);
                notifyCellChanged(startCell);
            }
            startCell = cells[row][col];
            startCell.setType(Cell.CellType.START);
            notifyCellChanged(startCell);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void setEndCell(int row, int col) {
        lock.writeLock().lock();
        try {
            if (endCell != null) {
                endCell.setType(Cell.CellType.EMPTY);
                notifyCellChanged(endCell);
            }
            endCell = cells[row][col];
            endCell.setType(Cell.CellType.END);
            notifyCellChanged(endCell);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void toggleWall(int row, int col) {
        lock.writeLock().lock();
        try {
            Cell cell = cells[row][col];
            if (cell == startCell || cell == endCell) {
                return;
            }
            if (cell.getType() == Cell.CellType.WALL) {
                cell.setType(Cell.CellType.EMPTY);
            } else {
                cell.setType(Cell.CellType.WALL);
            }
            notifyCellChanged(cell);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void setTerrain(int row, int col, Cell.TerrainType terrainType) {
        lock.writeLock().lock();
        try {
            Cell cell = cells[row][col];
            cell.setTerrain(terrainType);
            notifyCellChanged(cell);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Sets the logical type of the given cell and notifies observers.
     */
    public void setCellType(int row, int col, Cell.CellType type) {
        lock.writeLock().lock();
        try {
            Cell cell = cells[row][col];
            cell.setType(type);
            notifyCellChanged(cell);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void clearPathAndVisited() {
        lock.writeLock().lock();
        try {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    Cell cell = cells[r][c];
                    if (cell.getType() == Cell.CellType.PATH || cell.getType() == Cell.CellType.VISITED) {
                        cell.setType(Cell.CellType.EMPTY);
                        notifyCellChanged(cell);
                    }
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void markVisited(Cell cell) {
        lock.writeLock().lock();
        try {
            if (cell != startCell && cell != endCell && cell.getType() == Cell.CellType.EMPTY) {
                cell.setType(Cell.CellType.VISITED);
                notifyCellChanged(cell);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void markPath(Cell cell) {
        lock.writeLock().lock();
        try {
            if (cell != startCell && cell != endCell) {
                cell.setType(Cell.CellType.PATH);
                notifyCellChanged(cell);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
}

