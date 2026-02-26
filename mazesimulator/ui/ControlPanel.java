package mazesimulator.ui;

import mazesimulator.algorithms.generation.KruskalsAlgorithm;
import mazesimulator.algorithms.generation.MazeGenerator;
import mazesimulator.algorithms.generation.PrimsAlgorithm;
import mazesimulator.algorithms.generation.RandomDivision;
import mazesimulator.algorithms.generation.RecursiveBacktracking;
import mazesimulator.algorithms.pathfinding.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Control panel containing algorithm selectors and simulation controls.
 */
public class ControlPanel extends JPanel {

    private final JComboBox<String> generationCombo;
    private final JComboBox<String> pathfindingCombo;
    private final JButton generateButton;
    private final JButton solveButton;
    private final JButton raceButton;
    private final JButton pauseButton;
    private final JButton resumeButton;
    private final JButton stepButton;
    private final JButton clearButton;
    private final JButton exportJsonButton;
    private final JButton importJsonButton;
    private final JButton savePngButton;

    private final SpeedSlider speedSlider;

    private final Map<String, MazeGenerator> generators = new LinkedHashMap<>();
    private final Map<String, PathfindingAlgorithm> pathfinders = new LinkedHashMap<>();

    public ControlPanel() {
        setLayout(new GridBagLayout());
        setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        // Generators
        addLabel("Generation Algorithm", gbc);
        generationCombo = new JComboBox<>();
        addComponent(generationCombo, gbc);

        // Pathfinders
        addLabel("Pathfinding Algorithm", gbc);
        pathfindingCombo = new JComboBox<>();
        addComponent(pathfindingCombo, gbc);

        // Speed slider
        addLabel("Speed", gbc);
        speedSlider = new SpeedSlider();
        addComponent(speedSlider, gbc);

        // Buttons row 1
        generateButton = new JButton("Generate");
        solveButton = new JButton("Solve");
        raceButton = new JButton("Race");
        JPanel row1 = new JPanel(new GridLayout(1, 0, 4, 4));
        row1.setOpaque(false);
        row1.add(generateButton);
        row1.add(solveButton);
        row1.add(raceButton);
        addComponent(row1, gbc);

        // Buttons row 2
        pauseButton = new JButton("Pause");
        resumeButton = new JButton("Resume");
        stepButton = new JButton("Step");
        JPanel row2 = new JPanel(new GridLayout(1, 0, 4, 4));
        row2.setOpaque(false);
        row2.add(pauseButton);
        row2.add(resumeButton);
        row2.add(stepButton);
        addComponent(row2, gbc);

        // Buttons row 3
        clearButton = new JButton("Clear");
        exportJsonButton = new JButton("Export JSON");
        importJsonButton = new JButton("Import JSON");
        savePngButton = new JButton("Save PNG");
        JPanel row3 = new JPanel(new GridLayout(1, 0, 4, 4));
        row3.setOpaque(false);
        row3.add(clearButton);
        row3.add(exportJsonButton);
        row3.add(importJsonButton);
        row3.add(savePngButton);
        addComponent(row3, gbc);

        populateAlgorithms();
    }

    private void addLabel(String text, GridBagConstraints gbc) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.LIGHT_GRAY);
        gbc.gridx = 0;
        gbc.weightx = 0;
        add(label, gbc);
        gbc.gridy++;
    }

    private void addComponent(JComponent comp, GridBagConstraints gbc) {
        gbc.gridx = 0;
        gbc.weightx = 1;
        add(comp, gbc);
        gbc.gridy++;
    }

    private void populateAlgorithms() {
        generators.put("Recursive Backtracking", new RecursiveBacktracking());
        generators.put("Prim's Algorithm", new PrimsAlgorithm());
        generators.put("Kruskal's Algorithm", new KruskalsAlgorithm());
        generators.put("Random Division", new RandomDivision());

        pathfinders.put("BFS", new BFS());
        pathfinders.put("DFS", new DFS());
        pathfinders.put("Dijkstra", new Dijkstra());
        pathfinders.put("A*", new AStar());
        pathfinders.put("Greedy Best-First", new GreedyBestFirst());

        for (String name : generators.keySet()) {
            generationCombo.addItem(name);
        }
        for (String name : pathfinders.keySet()) {
            pathfindingCombo.addItem(name);
        }
        generationCombo.setSelectedIndex(0);
        pathfindingCombo.setSelectedIndex(2); // Dijkstra by default
    }

    public void bindGenerate(Consumer<MazeGenerator> consumer) {
        generateButton.addActionListener(e -> {
            MazeGenerator g = generators.get((String) generationCombo.getSelectedItem());
            if (g != null) consumer.accept(g);
        });
    }

    public void bindSolve(Consumer<PathfindingAlgorithm> consumer) {
        solveButton.addActionListener(e -> {
            PathfindingAlgorithm a = pathfinders.get((String) pathfindingCombo.getSelectedItem());
            if (a != null) consumer.accept(a);
        });
    }

    public void bindRace(Consumer<PathfindingAlgorithm[]> consumer) {
        raceButton.addActionListener(e -> {
            String[] options = pathfinders.keySet().toArray(new String[0]);
            String first = (String) JOptionPane.showInputDialog(
                    this,
                    "Select first algorithm:",
                    "Race",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );
            if (first == null) return;
            String second = (String) JOptionPane.showInputDialog(
                    this,
                    "Select second algorithm:",
                    "Race",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[1]
            );
            if (second == null) return;
            consumer.accept(new PathfindingAlgorithm[]{
                    pathfinders.get(first),
                    pathfinders.get(second)
            });
        });
    }

    public void bindPause(ActionListener listener) {
        pauseButton.addActionListener(listener);
    }

    public void bindResume(ActionListener listener) {
        resumeButton.addActionListener(listener);
    }

    public void bindStep(ActionListener listener) {
        stepButton.addActionListener(listener);
    }

    public void bindClear(ActionListener listener) {
        clearButton.addActionListener(listener);
    }

    public void bindExportJson(ActionListener listener) {
        exportJsonButton.addActionListener(listener);
    }

    public void bindImportJson(ActionListener listener) {
        importJsonButton.addActionListener(listener);
    }

    public void bindSavePng(ActionListener listener) {
        savePngButton.addActionListener(listener);
    }

    public void onSpeedChanged(java.util.function.IntConsumer consumer) {
        speedSlider.addChangeListener(e -> consumer.accept(speedSlider.getValue()));
    }
}

