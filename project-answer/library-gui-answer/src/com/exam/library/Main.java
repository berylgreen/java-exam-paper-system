package com.exam.library;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BorrowFormFrame frame = new BorrowFormFrame();
            frame.setVisible(true);
        });
    }
}
