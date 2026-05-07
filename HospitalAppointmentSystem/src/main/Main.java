package main;

import database.DatabaseConnection;
import exception.DatabaseException;
import ui.LoginScreen;
import ui.SplashScreen;
import util.UIHelper;

import javax.swing.*;

/**
 * MediSlot — Hospital Appointment Management System
 * Main entry point. Demonstrates Multithreading via EDT, splash animation.
 *
 * Architecture:
 *  - Model:      Plain Java POJOs (Patient, Doctor, Appointment, Prescription, Admin)
 *  - Service:    Business logic layer with JDBC + PreparedStatement
 *  - UI:         Java Swing with custom painting, CardLayout navigation
 *  - Database:   MySQL via JDBC singleton connection
 *  - Validation: Centralized Validator + custom Exception types
 *  - Session:    SessionManager singleton for authenticated user state
 */
public class Main {
    public static void main(String[] args) {
        // Apply system look and feel on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Fall back to default cross-platform L&F
            }
            UIHelper.setUIDefaults();

            // Show splash screen, then test DB connection, then show login
            SplashScreen splash = new SplashScreen();
            splash.showSplash(() -> {
                // Test database connectivity
                if (!DatabaseConnection.testConnection()) {
                    int choice = JOptionPane.showConfirmDialog(
                        null,
                        "Cannot connect to MySQL database.\n\n" +
                        "Please ensure:\n" +
                        "1. MySQL is running on localhost:3306\n" +
                        "2. Database 'hospital_management_system' exists\n" +
                        "3. Credentials in DatabaseConnection.java are correct\n" +
                        "4. mysql-connector-j-8.x.x.jar is in the /lib folder\n\n" +
                        "Continue anyway? (UI will show but DB operations will fail)",
                        "Database Connection Error",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                    );
                    if (choice != JOptionPane.YES_OPTION) {
                        System.exit(0);
                        return;
                    }
                }

                // Show login screen
                SwingUtilities.invokeLater(() -> {
                    LoginScreen login = new LoginScreen();
                    login.setVisible(true);
                });
            });

            // Shutdown hook — close DB connection gracefully
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                DatabaseConnection.closeConnection();
                System.out.println("MediSlot shutdown — DB connection closed.");
            }, "ShutdownHook"));
        });
    }
}
