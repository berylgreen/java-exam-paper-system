package com.exam.hospital;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TriageFrame frame = new TriageFrame();
            frame.setVisible(true);
        });
    }
}
