package ui;

import exception.ValidationException;
import model.Patient;
import service.PatientService;
import util.AppColors;
import util.AppFonts;
import util.SessionManager;
import util.UIHelper;
import validation.Validator;

import javax.swing.*;
import java.awt.*;

/**
 * Patient profile edit screen with update and password change functionality.
 */
public class PatientProfilePanel extends JPanel {
    private final PatientService patientService = new PatientService();
    private final Patient patient = SessionManager.getInstance().getPatient();

    public PatientProfilePanel() {
        setBackground(AppColors.LIGHT_GRAY);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("My Profile");
        title.setFont(AppFonts.HEADING_LG);
        title.setForeground(AppColors.TEXT_HEADING);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        // Profile card
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(AppColors.BORDER_GRAY, 1, true),
            BorderFactory.createEmptyBorder(28, 32, 28, 32)
        ));

        JLabel secTitle = new JLabel("Personal Information");
        secTitle.setFont(AppFonts.HEADING_SM);
        secTitle.setForeground(AppColors.TEXT_HEADING);
        secTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField nameField  = UIHelper.styledTextField(null);
        JTextField ageField   = UIHelper.styledTextField(null);
        JTextField phoneField = UIHelper.styledTextField(null);
        JTextField addrField  = UIHelper.styledTextField(null);
        JComboBox<String> genderCombo = UIHelper.styledCombo(new String[]{"Male", "Female", "Other"});
        JComboBox<String> bloodCombo  = UIHelper.styledCombo(new String[]{"Unknown", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});

        nameField.setText(patient.getFullName());
        ageField.setText(String.valueOf(patient.getAge()));
        phoneField.setText(patient.getPhone());
        addrField.setText(patient.getAddress() != null ? patient.getAddress() : "");
        genderCombo.setSelectedItem(patient.getGender());
        if (patient.getBloodGroup() != null && !patient.getBloodGroup().isEmpty()) {
            bloodCombo.setSelectedItem(patient.getBloodGroup());
        }

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 14));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.add(UIHelper.labeledField("Full Name *", nameField));
        grid.add(UIHelper.labeledField("Age *", ageField));
        grid.add(UIHelper.labeledField("Gender *", genderCombo));
        grid.add(UIHelper.labeledField("Blood Group", bloodCombo));
        grid.add(UIHelper.labeledField("Phone Number *", phoneField));
        grid.add(UIHelper.labeledField("Address", addrField));

        JLabel emailLabel = new JLabel("Email: " + patient.getEmail() + "  (cannot be changed)");
        emailLabel.setFont(AppFonts.SMALL);
        emailLabel.setForeground(AppColors.TEXT_MUTED);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel errLbl = new JLabel(" ");
        errLbl.setFont(AppFonts.SMALL);
        errLbl.setForeground(AppColors.RED);
        errLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton saveBtn = UIHelper.primaryButton("Save Changes");
        saveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBtn.addActionListener(e -> {
            try {
                String name  = nameField.getText().trim();
                String ageS  = ageField.getText().trim();
                String phone = phoneField.getText().trim();
                String addr  = addrField.getText().trim();
                String gender= (String) genderCombo.getSelectedItem();
                String blood = (String) bloodCombo.getSelectedItem();

                Validator.validateNotEmpty(name, "Full Name");
                Validator.validateAge(ageS);
                Validator.validatePhone(phone);

                patient.setFullName(name);
                patient.setAge(Integer.parseInt(ageS));
                patient.setPhone(phone);
                patient.setAddress(addr);
                patient.setGender(gender);
                patient.setBloodGroup("Unknown".equals(blood) ? "" : blood);

                boolean ok = patientService.updateProfile(patient);
                if (ok) UIHelper.showSuccess(PatientProfilePanel.this, "Profile updated successfully.");
                else    errLbl.setText("⚠ Update failed. Please try again.");
            } catch (ValidationException ve) {
                errLbl.setText("⚠ " + ve.getMessage());
            }
        });

        // Password change section
        JSeparator sep = UIHelper.separator();
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel pwTitle = new JLabel("Change Password");
        pwTitle.setFont(AppFonts.HEADING_SM);
        pwTitle.setForeground(AppColors.TEXT_HEADING);
        pwTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField oldPw  = UIHelper.styledPasswordField(null);
        JPasswordField newPw  = UIHelper.styledPasswordField(null);
        JPasswordField confPw = UIHelper.styledPasswordField(null);

        JPanel pwGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        pwGrid.setOpaque(false);
        pwGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        pwGrid.add(UIHelper.labeledField("Current Password", oldPw));
        pwGrid.add(UIHelper.labeledField("New Password", newPw));
        pwGrid.add(UIHelper.labeledField("Confirm New Password", confPw));

        JLabel pwErrLbl = new JLabel(" ");
        pwErrLbl.setFont(AppFonts.SMALL);
        pwErrLbl.setForeground(AppColors.RED);
        pwErrLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton changePwBtn = UIHelper.outlineButton("Change Password");
        changePwBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        changePwBtn.addActionListener(e -> {
            try {
                String oldP  = new String(oldPw.getPassword());
                String newP  = new String(newPw.getPassword());
                String confP = new String(confPw.getPassword());
                Validator.validateNotEmpty(oldP, "Current Password");
                Validator.validatePassword(newP);
                Validator.validatePasswordMatch(newP, confP);
                patientService.changePassword(patient.getId(), oldP, newP);
                UIHelper.showSuccess(PatientProfilePanel.this, "Password changed successfully.");
                oldPw.setText(""); newPw.setText(""); confPw.setText("");
                pwErrLbl.setText(" ");
            } catch (ValidationException ve) {
                pwErrLbl.setText("⚠ " + ve.getMessage());
            } catch (Exception ex) {
                pwErrLbl.setText("⚠ " + ex.getMessage());
            }
        });

        card.add(secTitle);
        card.add(Box.createVerticalStrut(16));
        card.add(grid);
        card.add(Box.createVerticalStrut(8));
        card.add(emailLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(errLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(saveBtn);
        card.add(Box.createVerticalStrut(24));
        card.add(sep);
        card.add(Box.createVerticalStrut(20));
        card.add(pwTitle);
        card.add(Box.createVerticalStrut(12));
        card.add(pwGrid);
        card.add(Box.createVerticalStrut(8));
        card.add(pwErrLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(changePwBtn);

        add(title, BorderLayout.NORTH);
        add(card,  BorderLayout.CENTER);
    }
}
