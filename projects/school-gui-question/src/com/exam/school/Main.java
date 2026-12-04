package com.exam.school;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GradePanelFrame frame = new GradePanelFrame();
            frame.setVisible(true);
        });
    }
}
