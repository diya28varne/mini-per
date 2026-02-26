package mazesimulator.algorithms.generation;

import mazesimulator.model.Cell;
import mazesimulator.model.Maze;
import mazesimulator.utils.SimulationController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Kruskal's algorithm for maze generation using a disjoint-set union
 * over cell "rooms" connected by potential walls.
 */
public class KruskalsAlgorithm implements MazeGenerator {

    private static class Edge {
        final int r1, c1;
        final int r2, c2;
        final int wallRow, wallCol;

        Edge(int r1, int c1, int r2, int c2, int wallRow, int wallCol) {
            this.r1 = r1;
            this.c1 = c1;
            this.r2 = r2;
            this.c2 = c2;
            this.wallRow = wallRow;
            this.wallCol = wallCol;
        }
    }

    @Override
    public String getName() {
        return "Kruskal's Algorithm";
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

        // Identify "rooms" at even coordinates.
        int roomRows = (rows + 1) / 2;
        int roomCols = (cols + 1) / 2;
        int roomCount = roomRows * roomCols;

        DisjointSet ds = new DisjointSet(roomCount);

        List<Edge> edges = new ArrayList<>();
        for (int rr = 0; rr < roomRows; rr++) {
            for (int cc = 0; cc < roomCols; cc++) {
                int r = rr * 2;
                int c = cc * 2;
                // Carve room.
                if (r < rows && c < cols) {
                    maze.setCellType(r, c, Cell.CellType.EMPTY);
                }
                int id1 = rr * roomCols + cc;

                if (rr + 1 < roomRows) {
                    int r2 = (rr + 1) * 2;
                    int c2 = c;
                    int id2 = (rr + 1) * roomCols + cc;
                    int wallRow = r + 1;
                    int wallCol = c;
                    if (r2 < rows && c2 < cols && wallRow < rows) {
                        edges.add(new Edge(r, c, r2, c2, wallRow, wallCol));
                    }
                }
                if (cc + 1 < roomCols) {
                    int r2 = r;
                    int c2 = (cc + 1) * 2;
                    int id2 = rr * roomCols + (cc + 1);
                    int wallRow = r;
                    int wallCol = c + 1;
                    if (r2 < rows && c2 < cols && wallCol < cols) {
                        edges.add(new Edge(r, c, r2, c2, wallRow, wallCol));
                    }
                }
            }
        }

        Collections.shuffle(edges);

        for (Edge e : edges) {
            if (controller.isCancelled()) {
                throw new SimulationController.SimulationCancelledException();
            }
            int id1 = (e.r1 / 2) * roomCols + (e.c1 / 2);
            int id2 = (e.r2 / 2) * roomCols + (e.c2 / 2);
            if (ds.find(id1) != ds.find(id2)) {
                ds.union(id1, id2);
                maze.setCellType(e.wallRow, e.wallCol, Cell.CellType.EMPTY);
                controller.waitForNextStep();
            }
        }

        // Ensure start/end are carved.
        Cell start = maze.getStartCell();
        maze.setCellType(start.getRow(), start.getCol(), Cell.CellType.START);
        Cell end = maze.getEndCell();
        maze.setCellType(end.getRow(), end.getCol(), Cell.CellType.END);
    }

    private static class DisjointSet {
        private final int[] parent;
        private final int[] rank;

        DisjointSet(int size) {
            parent = new int[size];
            rank = new int[size];
            for (int i = 0; i < size; i++) {
                parent[i] = i;
                rank[i] = 0;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb) return;
            if (rank[ra] < rank[rb]) {
                parent[ra] = rb;
            } else if (rank[ra] > rank[rb]) {
                parent[rb] = ra;
            } else {
                parent[rb] = ra;
                rank[ra]++;
            }
        }
    }
}

