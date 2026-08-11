package com.kiit.sclfms;

import com.kiit.sclfms.ui.LoginFrame;

import javax.swing.*;

/**
 * Entry point for the Smart Campus Lost & Found Management System (SCLFMS).
 * Run this class to launch the application.
 */
public class SCLFMSApp {
    public static void main(String[] args) {
        // Use the OS look-and-feel where available for a native appearance.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to default look and feel
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
