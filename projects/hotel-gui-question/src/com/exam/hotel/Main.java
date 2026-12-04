package com.exam.hotel;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BookingWizardFrame frame = new BookingWizardFrame();
            frame.setVisible(true);
        });
    }
}
