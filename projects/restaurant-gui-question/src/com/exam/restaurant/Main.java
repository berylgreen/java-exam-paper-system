package com.exam.restaurant;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            OrderMenuFrame frame = new OrderMenuFrame();
            frame.setVisible(true);
        });
    }
}
