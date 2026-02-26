package mazesimulator.model;

/**
 * Observer interface for receiving updates when the maze changes.
 * <p>
 * Implemented by UI components (e.g., grid panel) and other listeners that
 * need to react to cell updates without coupling algorithms to Swing.
 */
public interface MazeObserver {

    /**
     * Called when an individual cell has changed its state.
     */
    void onCellUpdated(Cell cell);

    /**
     * Called when the maze has been reset or replaced.
     */
    void onMazeReset(Maze maze);
}

