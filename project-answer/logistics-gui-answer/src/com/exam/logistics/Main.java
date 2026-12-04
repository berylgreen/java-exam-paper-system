package com.exam.logistics;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ShipmentTrackerFrame frame = new ShipmentTrackerFrame();
            frame.setVisible(true);
        });
    }
}
