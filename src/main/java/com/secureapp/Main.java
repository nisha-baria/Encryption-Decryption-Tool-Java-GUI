package com.secureapp;

import com.secureapp.gui.MainWindow;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback to cross-platform Look and Feel
            }
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}