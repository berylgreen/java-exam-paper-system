package com.exam.bank;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BankFrame frame = new BankFrame(1000.0);
            frame.setVisible(true);
        });
    }
}
