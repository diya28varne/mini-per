package mazesimulator.model;

import java.awt.*;

/**
 * Represents a single cell in the maze grid.
 * <p>
 * This class is UI-agnostic. Rendering concerns are handled by the UI layer
 * which maps cell state and terrain to colors.
 */
public class Cell {

    public enum CellType {
        EMPTY,
        WALL,
        START,
        END,
        PATH,
        VISITED
    }

    public enum TerrainType {
        NORMAL(1, new Color(40, 40, 40)),
        SAND(3, new Color(96, 80, 40)),
        WATER(5, new Color(30, 60, 96));

        private final int cost;
        private final Color baseColor;

        TerrainType(int cost, Color baseColor) {
            this.cost = cost;
            this.baseColor = baseColor;
        }

        public int getCost() {
            return cost;
        }

        public Color getBaseColor() {
            return baseColor;
        }
    }

    private final int row;
    private final int col;

    private volatile CellType type;
    private volatile TerrainType terrain;

    public Cell(int row, int col, CellType type, TerrainType terrain) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.terrain = terrain;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public synchronized CellType getType() {
        return type;
    }

    public synchronized void setType(CellType type) {
        this.type = type;
    }

    public synchronized TerrainType getTerrain() {
        return terrain;
    }

    public synchronized void setTerrain(TerrainType terrain) {
        this.terrain = terrain;
    }

    /**
     * Returns the traversal cost of this cell.
     */
    public int getTraversalCost() {
        if (type == CellType.WALL) {
            return Integer.MAX_VALUE;
        }
        return terrain.getCost();
    }
}

