package ui;

import exception.DatabaseException;
import exception.ValidationException;
import model.Doctor;
import service.DoctorService;
import util.AppColors;
import util.AppFonts;
import util.UIHelper;
import validation.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Admin panel for full doctor CRUD — add, edit, delete, search, toggle availability.
 */
public class ManageDoctorsPanel extends JPanel {
    private final DoctorService doctorService = new DoctorService();

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;
    private JComboBox<String> specFilter;
    private List<Doctor>      currentList;

    public ManageDoctorsPanel() {
        setBackground(AppColors.LIGHT_GRAY);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        JLabel title = new JLabel("Manage Doctors");
        title.setFont(AppFonts.HEADING_LG);
        title.setForeground(AppColors.TEXT_HEADING);
        JLabel sub = new JLabel("Add, edit, and manage hospital doctors");
        sub.setFont(AppFonts.SUBHEADING);
        sub.setForeground(AppColors.TEXT_MUTED);
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(sub);
        JButton addBtn = UIHelper.primaryButton("+ Add Doctor");
        addBtn.addActionListener(e -> showDoctorDialog(null));
        header.add(titlePanel, BorderLayout.WEST);
        header.add(addBtn, BorderLayout.EAST);

        // Toolbar: search + specialization filter
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        searchField = UIHelper.styledTextField(null);
        searchField.setPreferredSize(new Dimension(220, 36));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { applyFilter(); }
        });
        toolbar.add(new JLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(Box.createHorizontalStrut(12));

        specFilter = UIHelper.styledCombo(new String[]{"All Specializations"});
        specFilter.setPreferredSize(new Dimension(200, 36));
        specFilter.addActionListener(e -> applyFilter());
        toolbar.add(new JLabel("Specialization:"));
        toolbar.add(specFilter);

        JButton refreshBtn = UIHelper.outlineButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(refreshBtn);

        // Table
        String[] cols = {"ID", "Name", "Specialization", "Experience", "Fee (₹)", "Status", "Phone", "Email", "Actions"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 8; }
        };
        table = UIHelper.styledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setPreferredWidth(180);
        table.getColumnModel().getColumn(8).setPreferredWidth(140);

        // Action buttons renderer/editor
        table.getColumn("Actions").setCellRenderer(new ActionRenderer());
        table.getColumn("Actions").setCellEditor(new ActionEditor());

        JScrollPane scroll = UIHelper.scrollArea(table);

        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(header);
        topPanel.add(toolbar);

        add(topPanel,  BorderLayout.NORTH);
        add(scroll,    BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<List<Doctor>, Void> worker = new SwingWorker<>() {
            @Override protected List<Doctor> doInBackground() {
                return doctorService.getAll();
            }
            @Override protected void done() {
                try {
                    currentList = get();
                    populateSpecFilter();
                    renderTable(currentList);
                } catch (Exception ex) {
                    UIHelper.showError(ManageDoctorsPanel.this, "Failed to load doctors: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void applyFilter() {
        if (currentList == null) return;
        String kw   = searchField.getText().trim().toLowerCase();
        String spec = (String) specFilter.getSelectedItem();
        List<Doctor> filtered = new java.util.ArrayList<>();
        for (Doctor d : currentList) {
            boolean matchKw   = kw.isEmpty() || d.getDoctorName().toLowerCase().contains(kw)
                                || d.getEmail().toLowerCase().contains(kw)
                                || d.getPhone().contains(kw);
            boolean matchSpec = "All Specializations".equals(spec) || d.getSpecialization().equals(spec);
            if (matchKw && matchSpec) filtered.add(d);
        }
        renderTable(filtered);
    }

    private void populateSpecFilter() {
        String current = (String) specFilter.getSelectedItem();
        specFilter.removeAllItems();
        specFilter.addItem("All Specializations");
        for (Doctor d : currentList) {
            boolean found = false;
            for (int i = 1; i < specFilter.getItemCount(); i++) {
                if (specFilter.getItemAt(i).equals(d.getSpecialization())) { found = true; break; }
            }
            if (!found) specFilter.addItem(d.getSpecialization());
        }
        if (current != null) specFilter.setSelectedItem(current);
    }

    private void renderTable(List<Doctor> list) {
        tableModel.setRowCount(0);
        for (Doctor d : list) {
            tableModel.addRow(new Object[]{
                d.getId(),
                d.getDoctorName(),
                d.getSpecialization(),
                d.getExperience() + " yrs",
                String.format("%.0f", d.getConsultationFee()),
                d.getAvailabilityStatus(),
                d.getPhone(),
                d.getEmail(),
                "actions"
            });
        }
    }

    private void showDoctorDialog(Doctor existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            isEdit ? "Edit Doctor" : "Add New Doctor", true);
        dialog.setSize(520, 560);
        UIHelper.centerOnScreen(dialog);

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel title = new JLabel(isEdit ? "Edit Doctor Details" : "Add New Doctor");
        title.setFont(AppFonts.HEADING_MD);
        title.setForeground(AppColors.TEXT_HEADING);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(24));

        JTextField nameField  = UIHelper.styledTextField(null);
        JTextField specField  = UIHelper.styledTextField(null);
        JTextField expField   = UIHelper.styledTextField(null);
        JTextField feeField   = UIHelper.styledTextField(null);
        JTextField phoneField = UIHelper.styledTextField(null);
        JTextField emailField = UIHelper.styledTextField(null);
        JTextField qualField  = UIHelper.styledTextField(null);
        JComboBox<String> statusCombo = UIHelper.styledCombo(
            new String[]{"Available", "Unavailable", "On Leave"});

        if (isEdit) {
            nameField.setText(existing.getDoctorName());
            specField.setText(existing.getSpecialization());
            expField.setText(String.valueOf(existing.getExperience()));
            feeField.setText(String.valueOf((int) existing.getConsultationFee()));
            phoneField.setText(existing.getPhone());
            emailField.setText(existing.getEmail());
            qualField.setText(existing.getQualification() != null ? existing.getQualification() : "");
            statusCombo.setSelectedItem(existing.getAvailabilityStatus());
        }

        JPanel grid = new JPanel(new GridLayout(0, 2, 12, 14));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.add(UIHelper.labeledField("Doctor Name *", nameField));
        grid.add(UIHelper.labeledField("Specialization *", specField));
        grid.add(UIHelper.labeledField("Experience (years) *", expField));
        grid.add(UIHelper.labeledField("Consultation Fee (₹) *", feeField));
        grid.add(UIHelper.labeledField("Phone *", phoneField));
        grid.add(UIHelper.labeledField("Email *", emailField));
        grid.add(UIHelper.labeledField("Qualification", qualField));
        grid.add(UIHelper.labeledField("Availability Status", statusCombo));
        panel.add(grid);

        JLabel errorLbl = new JLabel(" ");
        errorLbl.setFont(AppFonts.SMALL);
        errorLbl.setForeground(AppColors.RED);
        errorLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(Box.createVerticalStrut(10));
        panel.add(errorLbl);
        panel.add(Box.createVerticalStrut(8));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton saveBtn = isEdit ? UIHelper.primaryButton("Save Changes") : UIHelper.primaryButton("Add Doctor");
        JButton cancelBtn = UIHelper.outlineButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            try {
                String name  = nameField.getText().trim();
                String spec  = specField.getText().trim();
                String expS  = expField.getText().trim();
                String feeS  = feeField.getText().trim();
                String phone = phoneField.getText().trim();
                String email = emailField.getText().trim();
                String qual  = qualField.getText().trim();
                String status= (String) statusCombo.getSelectedItem();

                Validator.validateNotEmpty(name,  "Doctor Name");
                Validator.validateNotEmpty(spec,  "Specialization");
                Validator.validateExperience(expS);
                Validator.validateFee(feeS);
                Validator.validatePhone(phone);
                Validator.validateEmail(email);

                Doctor doc = isEdit ? existing : new Doctor();
                doc.setDoctorName(name);
                doc.setSpecialization(spec);
                doc.setExperience(Integer.parseInt(expS));
                doc.setConsultationFee(Double.parseDouble(feeS));
                doc.setPhone(phone);
                doc.setEmail(email);
                doc.setQualification(qual);
                doc.setAvailabilityStatus(status);

                if (isEdit) {
                    doctorService.updateDoctor(doc);
                    UIHelper.showSuccess(dialog, "Doctor updated successfully.");
                } else {
                    doctorService.addDoctor(doc);
                    UIHelper.showSuccess(dialog, "Doctor added successfully.\nDefault password: Doc@ + last 4 digits of phone.");
                }
                dialog.dispose();
                refresh();
            } catch (ValidationException ve) {
                errorLbl.setText("⚠ " + ve.getMessage());
            } catch (DatabaseException de) {
                errorLbl.setText("⚠ " + de.getMessage());
            }
        });
        btnRow.add(saveBtn);
        btnRow.add(Box.createHorizontalStrut(10));
        btnRow.add(cancelBtn);
        panel.add(btnRow);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private int getSelectedDoctorId(int row) {
        return (int) tableModel.getValueAt(row, 0);
    }

    // ── Action Button Renderer ───────────────────────────────────
    private class ActionRenderer implements javax.swing.table.TableCellRenderer {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        private final JButton edit = UIHelper.outlineButton("Edit");
        private final JButton del  = UIHelper.dangerButton("Delete");
        { panel.setOpaque(true); panel.add(edit); panel.add(del); }
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean foc, int row, int col) {
            panel.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
            return panel;
        }
    }

    private class ActionEditor extends DefaultCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        private final JButton editBtn = UIHelper.outlineButton("Edit");
        private final JButton delBtn  = UIHelper.dangerButton("Delete");
        private int currentRow;
        ActionEditor() {
            super(new JCheckBox());
            panel.setBackground(Color.WHITE);
            panel.add(editBtn);
            panel.add(delBtn);
            editBtn.addActionListener(e -> {
                fireEditingStopped();
                int id = getSelectedDoctorId(currentRow);
                Doctor doc = doctorService.getById(id);
                if (doc != null) showDoctorDialog(doc);
            });
            delBtn.addActionListener(e -> {
                fireEditingStopped();
                int id = getSelectedDoctorId(currentRow);
                if (UIHelper.confirm(ManageDoctorsPanel.this, "Delete this doctor? This cannot be undone.")) {
                    try {
                        doctorService.deleteDoctor(id);
                        UIHelper.showSuccess(ManageDoctorsPanel.this, "Doctor deleted.");
                        refresh();
                    } catch (DatabaseException de) {
                        UIHelper.showError(ManageDoctorsPanel.this, de.getMessage());
                    }
                }
            });
        }
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int row, int col) {
            this.currentRow = row;
            return panel;
        }
        public Object getCellEditorValue() { return "actions"; }
    }
}
