package com.exam.rental;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RentalCalculatorFrame frame = new RentalCalculatorFrame();
            frame.setVisible(true);
        });
    }
}
