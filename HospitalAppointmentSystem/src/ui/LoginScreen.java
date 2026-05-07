package ui;

import exception.AuthenticationException;
import model.User;
import service.AuthService;
import util.AppColors;
import util.AppFonts;
import util.SessionManager;
import util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Login screen with role selection, input validation, and session creation.
 */
public class LoginScreen extends JFrame {
    private final AuthService authService = new AuthService();

    private JComboBox<String> roleCombo;
    private JTextField        identifierField;
    private JPasswordField    passwordField;
    private JLabel            identifierLabel;
    private JButton           loginBtn;
    private JLabel            errorLabel;

    public LoginScreen() {
        setTitle("MediSlot — Login");
        setSize(920, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        UIHelper.centerOnScreen(this);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));

        // ── Left: Branding Panel ─────────────────────────────────
        JPanel left = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, AppColors.NAVY, 0, getHeight(),
                        new Color(0x1E3A5F));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(80, 50, 80, 50));

        JLabel logo = new JLabel("✚");
        logo.setFont(new Font("Segoe UI", Font.PLAIN, 56));
        logo.setForeground(AppColors.TEAL);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appName = new JLabel("MediSlot");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 36));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Hospital Management System");
        subtitle.setFont(AppFonts.SUBHEADING);
        subtitle.setForeground(new Color(0x94A3B8));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        left.add(Box.createVerticalGlue());
        left.add(logo);
        left.add(Box.createVerticalStrut(12));
        left.add(appName);
        left.add(Box.createVerticalStrut(8));
        left.add(subtitle);
        left.add(Box.createVerticalStrut(48));

        // Feature list
        String[] features = {
            "✓  Appointment Booking",
            "✓  Doctor Management",
            "✓  Prescription Tracking",
            "✓  Emergency Priority Queue",
            "✓  Analytics Dashboard"
        };
        for (String f : features) {
            JLabel fl = new JLabel(f);
            fl.setFont(AppFonts.BODY);
            fl.setForeground(new Color(0x64748B));
            fl.setAlignmentX(Component.CENTER_ALIGNMENT);
            fl.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            left.add(fl);
        }
        left.add(Box.createVerticalGlue());

        // ── Right: Login Form ────────────────────────────────────
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setMaximumSize(new Dimension(340, Integer.MAX_VALUE));

        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(AppFonts.HEADING_LG);
        heading.setForeground(AppColors.TEXT_HEADING);

        JLabel sub = new JLabel("Sign in to your account");
        sub.setFont(AppFonts.SUBHEADING);
        sub.setForeground(AppColors.TEXT_MUTED);

        // Role selector
        JLabel roleLabel = new JLabel("Login As");
        roleLabel.setFont(AppFonts.LABEL);
        roleLabel.setForeground(AppColors.TEXT_BODY);
        roleCombo = UIHelper.styledCombo(new String[]{"Patient", "Doctor", "Admin"});
        roleCombo.setMaximumSize(new Dimension(340, 40));
        roleCombo.addActionListener(e -> updateIdentifierLabel());

        // Identifier field
        identifierLabel = new JLabel("Email Address");
        identifierLabel.setFont(AppFonts.LABEL);
        identifierLabel.setForeground(AppColors.TEXT_BODY);
        identifierField = UIHelper.styledTextField(null);
        identifierField.setMaximumSize(new Dimension(340, 40));

        // Password field
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(AppFonts.LABEL);
        passLabel.setForeground(AppColors.TEXT_BODY);
        passwordField = UIHelper.styledPasswordField(null);
        passwordField.setMaximumSize(new Dimension(340, 40));
        passwordField.addActionListener(e -> doLogin());

        // Error label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(AppFonts.SMALL);
        errorLabel.setForeground(AppColors.RED);

        // Login button
        loginBtn = UIHelper.primaryButton("Sign In");
        loginBtn.setMaximumSize(new Dimension(340, 42));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());

        // Register link
        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        regRow.setOpaque(false);
        JLabel regText = new JLabel("New patient? ");
        regText.setFont(AppFonts.SMALL);
        regText.setForeground(AppColors.TEXT_MUTED);
        JButton regBtn = new JButton("Create an account");
        regBtn.setFont(AppFonts.SMALL_BOLD);
        regBtn.setForeground(AppColors.PRIMARY);
        regBtn.setContentAreaFilled(false);
        regBtn.setBorderPainted(false);
        regBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regBtn.addActionListener(e -> openRegister());
        regRow.add(regText);
        regRow.add(regBtn);

        // Default password hint
        JLabel hint = new JLabel("Doctor default password: Doc@ + last 4 digits of phone");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(0xA0AEC0));

        // Assemble form
        form.add(heading);
        form.add(Box.createVerticalStrut(4));
        form.add(sub);
        form.add(Box.createVerticalStrut(32));
        form.add(roleLabel);
        form.add(Box.createVerticalStrut(4));
        form.add(roleCombo);
        form.add(Box.createVerticalStrut(16));
        form.add(identifierLabel);
        form.add(Box.createVerticalStrut(4));
        form.add(identifierField);
        form.add(Box.createVerticalStrut(16));
        form.add(passLabel);
        form.add(Box.createVerticalStrut(4));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(8));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(8));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(20));
        form.add(regRow);
        form.add(Box.createVerticalStrut(16));
        form.add(hint);

        right.add(form);

        root.add(left);
        root.add(right);
        setContentPane(root);
    }

    private void updateIdentifierLabel() {
        String role = (String) roleCombo.getSelectedItem();
        if ("Admin".equals(role)) {
            identifierLabel.setText("Username");
            identifierField.setToolTipText("Enter admin username");
        } else {
            identifierLabel.setText("Email Address");
            identifierField.setToolTipText("Enter your email");
        }
    }

    private void doLogin() {
        String role       = (String) roleCombo.getSelectedItem();
        String identifier = identifierField.getText().trim();
        String password   = new String(passwordField.getPassword());

        if (identifier.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }

        loginBtn.setEnabled(false);
        loginBtn.setText("Signing in...");
        errorLabel.setText(" ");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return authService.login(role, identifier, password);
            }

            @Override
            protected void done() {
                loginBtn.setEnabled(true);
                loginBtn.setText("Sign In");
                try {
                    User user = get();
                    SessionManager.getInstance().login(user);
                    openDashboard(user);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    showError(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void openDashboard(User user) {
        dispose();
        switch (user.getRole()) {
            case "Admin":   new AdminDashboard().setVisible(true);   break;
            case "Doctor":  new DoctorDashboard().setVisible(true);  break;
            case "Patient": new PatientDashboard().setVisible(true); break;
        }
    }

    private void openRegister() {
        dispose();
        new RegistrationScreen().setVisible(true);
    }

    private void showError(String msg) {
        errorLabel.setText("⚠ " + msg);
    }
}
