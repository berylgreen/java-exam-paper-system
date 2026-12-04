package com.exam.smarthome;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SmartHomeFrame frame = new SmartHomeFrame();
            frame.setVisible(true);
        });
    }
}
