package com.exam.ecommerce;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CartFrame frame = new CartFrame();
            frame.setVisible(true);
        });
    }
}
