package mazesimulator.ui;

import javax.swing.*;

/**
 * Slider to control simulation speed from 1x to 10x.
 */
public class SpeedSlider extends JSlider {

    public SpeedSlider() {
        super(1, 10, 3);
        setPaintTicks(true);
        setMinorTickSpacing(1);
        setMajorTickSpacing(1);
        setPaintLabels(true);
        setToolTipText("Simulation speed");
    }
}

