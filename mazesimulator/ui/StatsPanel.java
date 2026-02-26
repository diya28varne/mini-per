package mazesimulator.ui;

import mazesimulator.model.PathResult;
import mazesimulator.utils.PerformanceTracker;

import javax.swing.*;
import java.awt.*;

/**
 * Displays real-time statistics about the currently running algorithm.
 */
public class StatsPanel extends JPanel {

    private final JLabel algorithmLabel = new JLabel("-");
    private final JLabel visitedLabel = new JLabel("0");
    private final JLabel pathLengthLabel = new JLabel("0");
    private final JLabel timeLabel = new JLabel("0 ms");
    private final JLabel efficiencyLabel = new JLabel("0.0");

    public StatsPanel() {
        setLayout(new GridLayout(0, 1, 4, 4));
        setBorder(BorderFactory.createTitledBorder("Statistics"));
        setOpaque(false);

        add(row("Algorithm:", algorithmLabel));
        add(row("Visited nodes:", visitedLabel));
        add(row("Path length:", pathLengthLabel));
        add(row("Execution time:", timeLabel));
        add(row("Efficiency:", efficiencyLabel));
    }

    private JPanel row(String label, JComponent value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setForeground(Color.LIGHT_GRAY);
        value.setForeground(Color.WHITE);
        panel.add(l, BorderLayout.WEST);
        panel.add(value, BorderLayout.EAST);
        return panel;
    }

    public void updateFrom(PathResult result, String algorithmName, PerformanceTracker tracker) {
        if (result == null) {
            algorithmLabel.setText("-");
            visitedLabel.setText("0");
            pathLengthLabel.setText("0");
            timeLabel.setText("0 ms");
            efficiencyLabel.setText("0.0");
            return;
        }
        algorithmLabel.setText(algorithmName);
        visitedLabel.setText(Integer.toString(result.getVisitedNodes()));
        pathLengthLabel.setText(Integer.toString(result.getPath().size()));
        long timeMs = tracker != null ? tracker.getElapsedMillis() : result.getExecutionTimeNanos() / 1_000_000L;
        timeLabel.setText(timeMs + " ms");
        efficiencyLabel.setText(String.format("%.3f", result.getEfficiencyRatio()));
    }
}

