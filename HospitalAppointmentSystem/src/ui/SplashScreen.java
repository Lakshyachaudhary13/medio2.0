package ui;

import util.AppColors;
import util.AppFonts;
import util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Animated splash screen shown on application startup.
 * Demonstrates Multithreading via SwingWorker.
 */
public class SplashScreen extends JWindow {
    private JProgressBar progressBar;
    private JLabel       statusLabel;

    public SplashScreen() {
        setSize(520, 320);
        UIHelper.centerOnScreen(this);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppColors.NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Decorative gradient band
                GradientPaint gp = new GradientPaint(0, 0, AppColors.PRIMARY, getWidth(), 0,
                        new Color(0x14B8A6));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), 5);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createLineBorder(AppColors.PRIMARY, 1));

        // Center panel
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(50, 50, 30, 50));

        // Logo / App name
        JLabel logo = new JLabel("✚ MediSlot");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Hospital Appointment Management System");
        tagline.setFont(AppFonts.SUBHEADING);
        tagline.setForeground(new Color(0x94A3B8));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel version = new JLabel("Version 1.0  |  Powered by Java Swing + MySQL");
        version.setFont(AppFonts.SMALL);
        version.setForeground(new Color(0x475569));
        version.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(logo);
        center.add(Box.createVerticalStrut(8));
        center.add(tagline);
        center.add(Box.createVerticalStrut(6));
        center.add(version);

        // Bottom panel with progress
        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 50, 30, 50));

        statusLabel = new JLabel("Initializing...");
        statusLabel.setFont(AppFonts.SMALL);
        statusLabel.setForeground(new Color(0x64748B));

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(false);
        progressBar.setBackground(new Color(0x1E293B));
        progressBar.setForeground(AppColors.PRIMARY);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(progressBar.getPreferredSize().width, 4));

        bottom.add(statusLabel, BorderLayout.NORTH);
        bottom.add(progressBar, BorderLayout.SOUTH);

        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);
    }

    public void showSplash(Runnable onComplete) {
        setVisible(true);
        // Animate progress in a background thread
        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                String[] steps = {
                    "Loading configuration...",
                    "Connecting to database...",
                    "Initializing services...",
                    "Loading resources...",
                    "Preparing UI..."
                };
                for (int i = 0; i <= 100; i++) {
                    int idx = Math.min(i / 20, steps.length - 1);
                    final int progress = i;
                    final String status = steps[idx];
                    SwingUtilities.invokeLater(() -> {
                        progressBar.setValue(progress);
                        statusLabel.setText(status);
                    });
                    Thread.sleep(20);
                }
                return null;
            }

            @Override
            protected void done() {
                Timer delay = new Timer(300, (ActionEvent e) -> {
                    setVisible(false);
                    dispose();
                    if (onComplete != null) onComplete.run();
                });
                delay.setRepeats(false);
                delay.start();
            }
        };
        worker.execute();
    }
}
