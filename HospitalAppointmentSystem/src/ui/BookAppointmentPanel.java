package ui;

import exception.AppointmentException;
import model.Appointment;
import model.Doctor;
import model.Patient;
import service.AppointmentService;
import service.DoctorService;
import util.AppColors;
import util.AppFonts;
import util.SessionManager;
import util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

/**
 * Book appointment screen — doctor browse, search, and booking form.
 * Implements double booking prevention and emergency priority booking.
 */
public class BookAppointmentPanel extends JPanel {
    private final DoctorService      doctorService = new DoctorService();
    private final AppointmentService apptService   = new AppointmentService();
    private final Patient patient = SessionManager.getInstance().getPatient();
    private final PatientDashboard   parent;

    private JTable            doctorTable;
    private DefaultTableModel doctorModel;
    private JTextField        searchField;
    private JComboBox<String> specFilter;
    private List<Doctor>      currentDoctors;

    // Booking form fields
    private JTextField   dateField, timeField, symptomsField;
    private JCheckBox    emergencyCheck;
    private JLabel       selectedDoctorLabel;
    private Doctor       selectedDoctor;
    private JLabel       errorLabel;

    public BookAppointmentPanel(PatientDashboard parent) {
        this.parent = parent;
        setBackground(AppColors.LIGHT_GRAY);
        setLayout(new BorderLayout(16, 0));
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        buildUI();
        loadDoctors();
    }

    private void buildUI() {
        // ── Left: Doctor list ────────────────────────────────────
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);

        JLabel title = new JLabel("Book an Appointment");
        title.setFont(AppFonts.HEADING_LG);
        title.setForeground(AppColors.TEXT_HEADING);
        JLabel sub = new JLabel("Select a doctor and fill in appointment details");
        sub.setFont(AppFonts.SUBHEADING);
        sub.setForeground(AppColors.TEXT_MUTED);
        JPanel hdr = new JPanel();
        hdr.setOpaque(false);
        hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        hdr.add(title);
        hdr.add(Box.createVerticalStrut(4));
        hdr.add(sub);

        // Search/filter toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        searchField = UIHelper.styledTextField(null);
        searchField.setPreferredSize(new Dimension(180, 34));
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) { filterDoctors(); }
        });
        toolbar.add(UIHelper.formLabel("Search:"));
        toolbar.add(searchField);

        specFilter = UIHelper.styledCombo(new String[]{"All Specializations"});
        specFilter.setPreferredSize(new Dimension(180, 34));
        specFilter.addActionListener(e -> filterDoctors());
        toolbar.add(UIHelper.formLabel("Spec:"));
        toolbar.add(specFilter);

        // Doctor table
        String[] cols = {"", "Doctor", "Specialization", "Exp", "Fee (₹)", "Status"};
        doctorModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        doctorTable = UIHelper.styledTable(doctorModel);
        doctorTable.getColumnModel().getColumn(0).setPreferredWidth(24);
        doctorTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        doctorTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        doctorTable.getColumnModel().getColumn(3).setPreferredWidth(50);
        doctorTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        doctorTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        doctorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        doctorTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { onDoctorSelected(); }
        });

        // Color availability column
        doctorTable.getColumnModel().getColumn(5).setCellRenderer(
            new javax.swing.table.DefaultTableCellRenderer() {
                public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                    super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                    if (!sel && v != null) {
                        setForeground(AppColors.availabilityColor(v.toString()));
                        setBackground(r % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
                    }
                    setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                    setFont(AppFonts.SMALL_BOLD);
                    return this;
                }
            });

        JScrollPane doctorScroll = UIHelper.scrollArea(doctorTable);

        JPanel topLeft = new JPanel();
        topLeft.setOpaque(false);
        topLeft.setLayout(new BoxLayout(topLeft, BoxLayout.Y_AXIS));
        topLeft.add(hdr);
        topLeft.add(toolbar);
        leftPanel.add(topLeft,      BorderLayout.NORTH);
        leftPanel.add(doctorScroll, BorderLayout.CENTER);

        // ── Right: Booking form ──────────────────────────────────
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(AppColors.BORDER_GRAY, 1, true),
            BorderFactory.createEmptyBorder(28, 28, 28, 28)
        ));
        rightPanel.setPreferredSize(new Dimension(320, Integer.MAX_VALUE));

        JLabel formTitle = new JLabel("Appointment Details");
        formTitle.setFont(AppFonts.HEADING_MD);
        formTitle.setForeground(AppColors.TEXT_HEADING);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        selectedDoctorLabel = new JLabel("No doctor selected");
        selectedDoctorLabel.setFont(AppFonts.BODY_BOLD);
        selectedDoctorLabel.setForeground(AppColors.PRIMARY);
        selectedDoctorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Available time slots hint
        JLabel timeHint = new JLabel("Available slots: 09:00, 10:00, 11:00, 14:00, 15:00, 16:00");
        timeHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        timeHint.setForeground(AppColors.TEXT_MUTED);
        timeHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        dateField     = UIHelper.styledTextField(null);
        timeField     = UIHelper.styledTextField(null);
        symptomsField = UIHelper.styledTextField(null);
        dateField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        timeField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        symptomsField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Time selector dropdown
        String[] slots = {"09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
                          "13:00", "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30"};
        JComboBox<String> timeCombo = UIHelper.styledCombo(slots);
        timeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        timeCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        emergencyCheck = new JCheckBox("Emergency / Priority Booking");
        emergencyCheck.setFont(AppFonts.BODY);
        emergencyCheck.setForeground(AppColors.RED);
        emergencyCheck.setOpaque(false);
        emergencyCheck.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(AppFonts.SMALL);
        errorLabel.setForeground(AppColors.RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton bookBtn = UIHelper.primaryButton("Book Appointment");
        bookBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        bookBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        bookBtn.addActionListener(e -> {
            String time = (String) timeCombo.getSelectedItem();
            doBook(dateField.getText().trim(), time + ":00",
                   symptomsField.getText().trim(), emergencyCheck.isSelected());
        });

        rightPanel.add(formTitle);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(selectedDoctorLabel);
        rightPanel.add(Box.createVerticalStrut(20));
        rightPanel.add(UIHelper.formLabel("Appointment Date (YYYY-MM-DD) *"));
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(dateField);
        rightPanel.add(Box.createVerticalStrut(14));
        rightPanel.add(UIHelper.formLabel("Time Slot *"));
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(timeCombo);
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(timeHint);
        rightPanel.add(Box.createVerticalStrut(14));
        rightPanel.add(UIHelper.formLabel("Symptoms / Reason for Visit"));
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(symptomsField);
        rightPanel.add(Box.createVerticalStrut(14));
        rightPanel.add(emergencyCheck);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(errorLabel);
        rightPanel.add(Box.createVerticalStrut(12));
        rightPanel.add(bookBtn);

        add(leftPanel,  BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }

    private void loadDoctors() {
        SwingWorker<List<Doctor>, Void> sw = new SwingWorker<>() {
            @Override protected List<Doctor> doInBackground() { return doctorService.getAvailable(); }
            @Override protected void done() {
                try {
                    currentDoctors = get();
                    populateSpecFilter();
                    renderDoctors(currentDoctors);
                } catch (Exception ignored) {}
            }
        };
        sw.execute();
    }

    private void populateSpecFilter() {
        specFilter.removeAllItems();
        specFilter.addItem("All Specializations");
        for (Doctor d : currentDoctors) {
            boolean found = false;
            for (int i = 1; i < specFilter.getItemCount(); i++) {
                if (specFilter.getItemAt(i).equals(d.getSpecialization())) { found = true; break; }
            }
            if (!found) specFilter.addItem(d.getSpecialization());
        }
    }

    private void filterDoctors() {
        if (currentDoctors == null) return;
        String kw   = searchField.getText().trim().toLowerCase();
        String spec = (String) specFilter.getSelectedItem();
        List<Doctor> filtered = new java.util.ArrayList<>();
        for (Doctor d : currentDoctors) {
            boolean mk = kw.isEmpty() || d.getDoctorName().toLowerCase().contains(kw)
                         || d.getSpecialization().toLowerCase().contains(kw);
            boolean ms = "All Specializations".equals(spec) || d.getSpecialization().equals(spec);
            if (mk && ms) filtered.add(d);
        }
        renderDoctors(filtered);
    }

    private void renderDoctors(List<Doctor> list) {
        doctorModel.setRowCount(0);
        for (Doctor d : list) {
            doctorModel.addRow(new Object[]{
                "◉", d.getDoctorName(), d.getSpecialization(),
                d.getExperience() + "y", (int) d.getConsultationFee(),
                d.getAvailabilityStatus()
            });
        }
    }

    private void onDoctorSelected() {
        int row = doctorTable.getSelectedRow();
        if (row < 0 || currentDoctors == null) return;
        // Map visible row to currentDoctors — use name matching
        String name = doctorModel.getValueAt(row, 1).toString();
        selectedDoctor = currentDoctors.stream()
            .filter(d -> d.getDoctorName().equals(name)).findFirst().orElse(null);
        if (selectedDoctor != null) {
            selectedDoctorLabel.setText(selectedDoctor.getDoctorName() + " — " +
                selectedDoctor.getSpecialization() + " (₹" + (int) selectedDoctor.getConsultationFee() + ")");
        }
    }

    private void doBook(String date, String time, String symptoms, boolean emergency) {
        if (selectedDoctor == null) {
            errorLabel.setText("⚠ Please select a doctor from the list.");
            return;
        }
        if (date.isEmpty()) {
            errorLabel.setText("⚠ Please enter an appointment date (YYYY-MM-DD).");
            return;
        }
        try {
            Date sqlDate = Date.valueOf(date);
            if (sqlDate.before(new Date(System.currentTimeMillis() - 86400000L))) {
                errorLabel.setText("⚠ Date cannot be in the past.");
                return;
            }
            Time sqlTime = Time.valueOf(time);
            Appointment appt = new Appointment(patient.getId(), selectedDoctor.getId(),
                sqlDate, sqlTime, symptoms, emergency);

            SwingWorker<Integer, Void> sw = new SwingWorker<>() {
                @Override protected Integer doInBackground() throws AppointmentException {
                    return apptService.bookAppointment(appt);
                }
                @Override protected void done() {
                    try {
                        int id = get();
                        if (id > 0) {
                            UIHelper.showSuccess(BookAppointmentPanel.this,
                                "Appointment booked successfully!\nAppointment ID: " + id +
                                "\nStatus: Pending (awaiting doctor approval)");
                            clearForm();
                            parent.navigateTo("history");
                        }
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        errorLabel.setText("⚠ " + cause.getMessage());
                    }
                }
            };
            sw.execute();
        } catch (IllegalArgumentException e) {
            errorLabel.setText("⚠ Invalid date or time format. Use YYYY-MM-DD.");
        }
    }

    private void clearForm() {
        dateField.setText("");
        symptomsField.setText("");
        emergencyCheck.setSelected(false);
        selectedDoctor = null;
        selectedDoctorLabel.setText("No doctor selected");
        doctorTable.clearSelection();
        errorLabel.setText(" ");
    }
}
