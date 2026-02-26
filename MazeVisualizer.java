import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class MazeVisualizer extends JPanel {

    private final int ROWS = 20;
    private final int COLS = 20;
    private final int CELL_SIZE = 30;

    private int[][] maze = new int[ROWS][COLS];
    private boolean[][] visited = new boolean[ROWS][COLS];
    private Point[][] parent = new Point[ROWS][COLS];

    private Point start = new Point(0, 0);
    private Point end = new Point(19, 19);

    public MazeVisualizer() {

        setPreferredSize(new Dimension(COLS * CELL_SIZE, ROWS * CELL_SIZE));

        generateRandomMaze();

        JButton solveButton = new JButton("Solve BFS");
        solveButton.addActionListener(e -> new Thread(this::solveBFS).start());

        JFrame frame = new JFrame("Algorithm Visualizer - BFS");
        frame.setLayout(new BorderLayout());
        frame.add(this, BorderLayout.CENTER);
        frame.add(solveButton, BorderLayout.SOUTH);

        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void generateRandomMaze() {
        Random rand = new Random();
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                maze[i][j] = rand.nextInt(4) == 0 ? 1 : 0; // random walls
                visited[i][j] = false;
            }
        }
        maze[start.x][start.y] = 0;
        maze[end.x][end.y] = 0;
    }

    private void solveBFS() {
        Queue<Point> queue = new LinkedList<>();
        queue.add(start);
        visited[start.x][start.y] = true;

        int[] dx = {-1, 1, 0, 0};
        int[] dy = {0, 0, -1, 1};

        while (!queue.isEmpty()) {
            Point current = queue.poll();

            if (current.equals(end)) {
                drawPath();
                return;
            }

            for (int i = 0; i < 4; i++) {
                int nx = current.x + dx[i];
                int ny = current.y + dy[i];

                if (isValid(nx, ny)) {
                    visited[nx][ny] = true;
                    parent[nx][ny] = current;
                    queue.add(new Point(nx, ny));
                    repaint();
                    sleep(30);
                }
            }
        }
    }

    private boolean isValid(int x, int y) {
        return x >= 0 && y >= 0 &&
                x < ROWS && y < COLS &&
                maze[x][y] == 0 &&
                !visited[x][y];
    }

    private void drawPath() {
        Point p = end;
        while (!p.equals(start)) {
            maze[p.x][p.y] = 2;
            p = parent[p.x][p.y];
            repaint();
            sleep(40);
        }
    }

    private void sleep(int ms) {
        try { Thread.sleep(ms); } catch (Exception ignored) {}
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {

                if (maze[i][j] == 1)
                    g.setColor(Color.BLACK);        // Wall
                else if (maze[i][j] == 2)
                    g.setColor(Color.YELLOW);       // Final Path
                else if (visited[i][j])
                    g.setColor(Color.CYAN);         // Exploring
                else
                    g.setColor(Color.WHITE);        // Empty

                g.fillRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                g.setColor(Color.GRAY);
                g.drawRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }

        g.setColor(Color.GREEN);
        g.fillRect(start.y * CELL_SIZE, start.x * CELL_SIZE, CELL_SIZE, CELL_SIZE);

        g.setColor(Color.RED);
        g.fillRect(end.y * CELL_SIZE, end.x * CELL_SIZE, CELL_SIZE, CELL_SIZE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MazeVisualizer::new);
    }
}