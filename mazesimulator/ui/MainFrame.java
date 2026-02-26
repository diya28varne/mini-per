package mazesimulator.ui;

import mazesimulator.algorithms.generation.MazeGenerator;
import mazesimulator.algorithms.pathfinding.PathfindingAlgorithm;
import mazesimulator.controller.MazeController;
import mazesimulator.model.GridType;
import mazesimulator.model.Maze;
import mazesimulator.model.PathResult;
import mazesimulator.utils.MazeSerializer;
import mazesimulator.utils.SimulationController;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Main application window wiring together MVC components.
 */
public class MainFrame extends JFrame implements MazeController.PathResultListener {

    private static final int DEFAULT_ROWS = 25;
    private static final int DEFAULT_COLS = 35;
    private static final int CELL_SIZE = 24;

    private final Maze maze;
    private final SimulationController simulationController;
    private final MazeController controller;

    private final GridPanel gridPanel;
    private final ControlPanel controlPanel;
    private final StatsPanel statsPanel;

    public MainFrame() {
        super("Maze Simulator");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        installDarkTheme();

        this.maze = new Maze(DEFAULT_ROWS, DEFAULT_COLS, GridType.RECTANGULAR);
        this.simulationController = new SimulationController(60);
        this.controller = new MazeController(maze, simulationController);

        this.gridPanel = new GridPanel(maze, CELL_SIZE);
        this.controlPanel = new ControlPanel();
        this.statsPanel = new StatsPanel();

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(controlPanel, BorderLayout.NORTH);
        left.add(statsPanel, BorderLayout.SOUTH);

        add(left, BorderLayout.WEST);
        add(gridPanel, BorderLayout.CENTER);

        wireControls();

        pack();
        setLocationRelativeTo(null);
    }

    private void installDarkTheme() {
        UIManager.put("Panel.background", new Color(25, 25, 35));
        UIManager.put("OptionPane.background", new Color(30, 30, 40));
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        UIManager.put("Button.background", new Color(60, 60, 80));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Label.foreground", Color.WHITE);
        UIManager.put("ComboBox.background", new Color(45, 45, 60));
        UIManager.put("ComboBox.foreground", Color.WHITE);
        UIManager.put("Slider.background", new Color(25, 25, 35));
        UIManager.put("Slider.foreground", Color.WHITE);
    }

    private void wireControls() {
        controlPanel.bindGenerate(generator -> {
            controller.setGenerator(generator);
            controller.generateMazeAsync();
        });

        controlPanel.bindSolve(algorithm -> {
            controller.setPathfinder(algorithm);
            controller.findPathAsync(this);
        });

        controlPanel.bindRace(algorithms -> runRace(algorithms[0], algorithms[1]));

        controlPanel.bindPause(e -> simulationController.pause());
        controlPanel.bindResume(e -> simulationController.resume());
        controlPanel.bindStep(e -> simulationController.requestSingleStep());
        controlPanel.bindClear(e -> maze.clearPathAndVisited());

        controlPanel.bindExportJson(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Export Maze as JSON");
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                try {
                    MazeSerializer.saveToJson(maze, file);
                } catch (Exception ex) {
                    showError("Failed to export JSON: " + ex.getMessage());
                }
            }
        });

        controlPanel.bindImportJson(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Import Maze from JSON");
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                try {
                    MazeSerializer.loadFromJson(maze, file);
                } catch (Exception ex) {
                    showError("Failed to import JSON: " + ex.getMessage());
                }
            }
        });

        controlPanel.bindSavePng(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save Maze as PNG");
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                try {
                    MazeSerializer.saveAsPng(maze, file, CELL_SIZE);
                } catch (Exception ex) {
                    showError("Failed to save PNG: " + ex.getMessage());
                }
            }
        });

        controlPanel.onSpeedChanged(simulationController::setSpeedMultiplier);
    }

    private void runRace(PathfindingAlgorithm first, PathfindingAlgorithm second) {
        // Simple "race" that runs algorithms sequentially and compares statistics.
        controller.setPathfinder(first);
        controller.findPathAsync(result1 -> {
            PathResult r1 = result1;
            controller.setPathfinder(second);
            controller.findPathAsync(result2 -> {
                PathResult r2 = result2;
                SwingUtilities.invokeLater(() -> {
                    String message = String.format(
                            "<html><body>" +
                                    "<h3>Race results</h3>" +
                                    "<table border='0' cellspacing='4'>" +
                                    "<tr><th>Algorithm</th><th>Visited</th><th>Path length</th><th>Time (ms)</th></tr>" +
                                    "<tr><td>%s</td><td>%d</td><td>%d</td><td>%d</td></tr>" +
                                    "<tr><td>%s</td><td>%d</td><td>%d</td><td>%d</td></tr>" +
                                    "</table></body></html>",
                            first.getName(),
                            r1.getVisitedNodes(),
                            r1.getPath().size(),
                            r1.getExecutionTimeNanos() / 1_000_000L,
                            second.getName(),
                            r2.getVisitedNodes(),
                            r2.getPath().size(),
                            r2.getExecutionTimeNanos() / 1_000_000L
                    );
                    JOptionPane.showMessageDialog(
                            this,
                            message,
                            "Algorithm Race",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                });
            });
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void onPathCompleted(PathResult result) {
        SwingUtilities.invokeLater(() ->
                statsPanel.updateFrom(result, controller != null && result != null ? result.isPathFound() ? "Path" : "No Path" : "-", controller.getPerformanceTracker())
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}

