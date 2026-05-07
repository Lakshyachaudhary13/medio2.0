package ui;

import exception.ValidationException;
import model.Patient;
import service.AuthService;
import util.AppColors;
import util.AppFonts;
import util.UIHelper;
import validation.Validator;

import javax.swing.*;
import java.awt.*;

/**
 * Patient self-registration screen with full input validation.
 */
public class RegistrationScreen extends JFrame {
    private final AuthService authService = new AuthService();

    private JTextField     nameField, phoneField, emailField, ageField, addressField;
    private JPasswordField passField, confirmPassField;
    private JComboBox<String> genderCombo, bloodGroupCombo;
    private JLabel         errorLabel;
    private JButton        registerBtn;

    public RegistrationScreen() {
        setTitle("MediSlot — Patient Registration");
        setSize(820, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        UIHelper.centerOnScreen(this);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));

        // ── Left branding ────────────────────────────────────────
        JPanel left = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, AppColors.NAVY, 0, getHeight(), new Color(0x1E3A5F));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(80, 40, 80, 40));

        addCentered(left, makeLabel("✚", new Font("Segoe UI", Font.PLAIN, 52), AppColors.TEAL));
        left.add(Box.createVerticalStrut(12));
        addCentered(left, makeLabel("Join MediSlot", AppFonts.HEADING_LG, Color.WHITE));
        left.add(Box.createVerticalStrut(8));
        addCentered(left, makeLabel("Create your patient account", AppFonts.SUBHEADING, new Color(0x94A3B8)));
        left.add(Box.createVerticalStrut(40));

        String[] bullets = {"✓  Book doctor appointments", "✓  View prescriptions online",
                            "✓  Track appointment history", "✓  Get reminder notifications",
                            "✓  Emergency priority booking"};
        for (String b : bullets) {
            JLabel lbl = makeLabel(b, AppFonts.BODY, new Color(0x64748B));
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            left.add(lbl);
        }

        // ── Right: form ──────────────────────────────────────────
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(BorderFactory.createEmptyBorder(32, 48, 32, 48));

        JLabel heading = new JLabel("Create Account");
        heading.setFont(AppFonts.HEADING_LG);
        heading.setForeground(AppColors.TEXT_HEADING);
        JLabel subHeading = new JLabel("Fill in the details below to register");
        subHeading.setFont(AppFonts.SUBHEADING);
        subHeading.setForeground(AppColors.TEXT_MUTED);

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.add(heading);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subHeading);
        headerPanel.add(Box.createVerticalStrut(16));

        // Form grid
        JPanel grid = new JPanel(new GridLayout(0, 2, 12, 14));
        grid.setOpaque(false);

        nameField     = UIHelper.styledTextField(null);
        phoneField    = UIHelper.styledTextField(null);
        emailField    = UIHelper.styledTextField(null);
        ageField      = UIHelper.styledTextField(null);
        addressField  = UIHelper.styledTextField(null);
        passField     = UIHelper.styledPasswordField(null);
        confirmPassField = UIHelper.styledPasswordField(null);
        genderCombo   = UIHelper.styledCombo(new String[]{"Male", "Female", "Other"});
        bloodGroupCombo = UIHelper.styledCombo(new String[]{"Unknown", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});

        grid.add(UIHelper.labeledField("Full Name *", nameField));
        grid.add(UIHelper.labeledField("Age *", ageField));
        grid.add(UIHelper.labeledField("Gender *", genderCombo));
        grid.add(UIHelper.labeledField("Blood Group", bloodGroupCombo));
        grid.add(UIHelper.labeledField("Phone Number *", phoneField));
        grid.add(UIHelper.labeledField("Email Address *", emailField));
        grid.add(UIHelper.labeledField("Password *", passField));
        grid.add(UIHelper.labeledField("Confirm Password *", confirmPassField));
        grid.add(UIHelper.labeledField("Address", addressField));

        errorLabel = new JLabel(" ");
        errorLabel.setFont(AppFonts.SMALL);
        errorLabel.setForeground(AppColors.RED);

        registerBtn = UIHelper.primaryButton("Create Account");
        registerBtn.addActionListener(e -> doRegister());

        JButton backBtn = UIHelper.outlineButton("Back to Login");
        backBtn.addActionListener(e -> { dispose(); new LoginScreen().setVisible(true); });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(registerBtn);
        btnRow.add(Box.createHorizontalStrut(12));
        btnRow.add(backBtn);

        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.add(headerPanel);
        formPanel.add(grid);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(errorLabel);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(btnRow);

        right.add(formPanel, BorderLayout.CENTER);
        root.add(left);
        root.add(right);
        setContentPane(root);
    }

    private void doRegister() {
        try {
            String name     = nameField.getText().trim();
            String ageStr   = ageField.getText().trim();
            String gender   = (String) genderCombo.getSelectedItem();
            String phone    = phoneField.getText().trim();
            String email    = emailField.getText().trim();
            String pass     = new String(passField.getPassword());
            String confirm  = new String(confirmPassField.getPassword());
            String address  = addressField.getText().trim();
            String blood    = (String) bloodGroupCombo.getSelectedItem();

            Validator.validateNotEmpty(name,  "Full Name");
            Validator.validateAge(ageStr);
            Validator.validatePhone(phone);
            Validator.validateEmail(email);
            Validator.validatePassword(pass);
            Validator.validatePasswordMatch(pass, confirm);

            int age = Integer.parseInt(ageStr);
            Patient patient = new Patient(name, age, gender, phone, email, pass, address);
            if (!"Unknown".equals(blood)) patient.setBloodGroup(blood);

            registerBtn.setEnabled(false);
            registerBtn.setText("Registering...");

            SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
                @Override protected Boolean doInBackground() throws Exception {
                    return authService.registerPatient(patient);
                }
                @Override protected void done() {
                    registerBtn.setEnabled(true);
                    registerBtn.setText("Create Account");
                    try {
                        boolean ok = get();
                        if (ok) {
                            UIHelper.showSuccess(RegistrationScreen.this,
                                "Account created successfully!\nPlease login with your credentials.");
                            dispose();
                            new LoginScreen().setVisible(true);
                        }
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        errorLabel.setText("⚠ " + cause.getMessage());
                    }
                }
            };
            worker.execute();

        } catch (ValidationException ve) {
            errorLabel.setText("⚠ " + ve.getMessage());
        }
    }

    private void addCentered(JPanel panel, JLabel lbl) {
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lbl);
    }

    private JLabel makeLabel(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(color);
        return lbl;
    }
}
