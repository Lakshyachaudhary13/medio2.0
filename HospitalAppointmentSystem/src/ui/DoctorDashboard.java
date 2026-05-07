package ui;

import model.Appointment;
import model.Doctor;
import model.Prescription;
import exception.DatabaseException;
import service.AppointmentService;
import service.DoctorService;
import service.PrescriptionService;
import util.AppColors;
import util.AppFonts;
import util.SessionManager;
import util.UIHelper;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.Date;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Doctor dashboard: view appointments, approve/reject/complete, add prescriptions.
 */
public class DoctorDashboard extends JFrame {
    private final AppointmentService apptService  = new AppointmentService();
    private final DoctorService      doctorService= new DoctorService();
    private final PrescriptionService rxService   = new PrescriptionService();
    private final Doctor doctor = SessionManager.getInstance().getDoctor();

    private JPanel        contentArea;
    private CardLayout    cardLayout;
    private JLabel        statsLabel;

    public DoctorDashboard() {
        setTitle("MediSlot — Doctor Dashboard");
        setSize(1200, 740);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 600));
        UIHelper.centerOnScreen(this);
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);

        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(AppColors.LIGHT_GRAY);

        contentArea.add(buildHomePanel(),       "home");
        contentArea.add(buildAppointmentsPanel(),"appointments");
        contentArea.add(buildEmergencyPanel(),  "emergency");
        contentArea.add(buildProfilePanel(),    "profile");

        add(contentArea, BorderLayout.CENTER);
        cardLayout.show(contentArea, "home");
    }

    private JPanel buildSidebar() {
        JPanel sb = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(AppColors.SIDEBAR_BG); g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sb.setPreferredSize(new Dimension(240, Integer.MAX_VALUE));
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));

        JPanel hdr = new JPanel(); hdr.setOpaque(false); hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));
        JLabel logoLbl = new JLabel("✚ MediSlot"); logoLbl.setFont(new Font("Segoe UI", Font.BOLD, 20)); logoLbl.setForeground(Color.WHITE);
        JLabel roleLbl = new JLabel("Doctor Portal"); roleLbl.setFont(AppFonts.SMALL); roleLbl.setForeground(AppColors.SIDEBAR_HEADING);
        hdr.add(logoLbl); hdr.add(roleLbl);
        sb.add(hdr);
        sb.add(docSep());

        sb.add(docSection("MENU"));
        sb.add(docNav("Dashboard",     "home"));
        sb.add(docNav("Appointments",  "appointments"));
        sb.add(docNav("Emergency Queue","emergency"));
        sb.add(docNav("My Profile",    "profile"));
        sb.add(Box.createVerticalGlue());
        sb.add(docSep());

        // Availability toggle
        JPanel availPanel = new JPanel(new BorderLayout(8, 0));
        availPanel.setOpaque(false);
        availPanel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel availLbl = new JLabel("Availability");
        availLbl.setFont(AppFonts.SMALL_BOLD);
        availLbl.setForeground(AppColors.SIDEBAR_TEXT);
        JButton availBtn = new JButton(doctor.getAvailabilityStatus());
        availBtn.setFont(AppFonts.SMALL_BOLD);
        availBtn.setForeground(AppColors.availabilityColor(doctor.getAvailabilityStatus()));
        availBtn.setContentAreaFilled(false);
        availBtn.setBorderPainted(false);
        availBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        availBtn.addActionListener(e -> toggleAvailability(availBtn));
        availPanel.add(availLbl, BorderLayout.WEST);
        availPanel.add(availBtn, BorderLayout.EAST);
        sb.add(availPanel);

        // User / logout
        JPanel up = new JPanel(new BorderLayout(8, 0));
        up.setOpaque(false); up.setBorder(BorderFactory.createEmptyBorder(12, 20, 16, 20));
        JLabel nameL = new JLabel(doctor.getDoctorName()); nameL.setFont(AppFonts.BODY_BOLD); nameL.setForeground(Color.WHITE);
        JLabel specL = new JLabel(doctor.getSpecialization()); specL.setFont(AppFonts.SMALL); specL.setForeground(AppColors.SIDEBAR_HEADING);
        JPanel np = new JPanel(); np.setOpaque(false); np.setLayout(new BoxLayout(np, BoxLayout.Y_AXIS));
        np.add(nameL); np.add(specL);
        JButton logoutBtn = new JButton("Logout"); logoutBtn.setFont(AppFonts.SMALL_BOLD); logoutBtn.setForeground(AppColors.RED);
        logoutBtn.setContentAreaFilled(false); logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> logout());
        up.add(np, BorderLayout.WEST); up.add(logoutBtn, BorderLayout.EAST);
        sb.add(up);
        return sb;
    }

    private JButton docNav(String label, String card) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                if (getModel().isRollover()) { g.setColor(AppColors.SIDEBAR_HOVER); g.fillRect(0,0,getWidth(),getHeight()); }
                super.paintComponent(g);
            }
        };
        btn.setFont(AppFonts.SIDEBAR_ITEM); btn.setForeground(AppColors.SIDEBAR_TEXT);
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 20));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> cardLayout.show(contentArea, card));
        return btn;
    }

    private JLabel docSection(String text) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(AppColors.SIDEBAR_HEADING); l.setBorder(BorderFactory.createEmptyBorder(20, 24, 6, 20));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); return l;
    }

    private JSeparator docSep() {
        JSeparator s = new JSeparator(); s.setForeground(new Color(0x1E293B));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1)); return s;
    }

    // ── Home Panel ───────────────────────────────────────────────
    private JPanel buildHomePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppColors.LIGHT_GRAY);
        p.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JLabel title = new JLabel("Welcome, " + doctor.getDoctorName());
        title.setFont(AppFonts.HEADING_LG); title.setForeground(AppColors.TEXT_HEADING);
        JLabel sub = new JLabel(doctor.getSpecialization() + "  |  " + doctor.getExperience() + " years experience  |  Fee: ₹" + (int)doctor.getConsultationFee());
        sub.setFont(AppFonts.SUBHEADING); sub.setForeground(AppColors.TEXT_MUTED);

        JPanel hdr = new JPanel(); hdr.setOpaque(false); hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));
        hdr.add(title); hdr.add(Box.createVerticalStrut(4)); hdr.add(sub);

        // Stat cards
        JLabel todayVal = new JLabel("—"), totalVal = new JLabel("—"), pendingVal = new JLabel("—");
        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0)); cards.setOpaque(false);
        cards.add(drStatCard("Today's Appointments", todayVal, AppColors.PRIMARY));
        cards.add(drStatCard("Total Appointments",   totalVal, AppColors.TEAL));
        cards.add(drStatCard("Pending Approval",     pendingVal, AppColors.ORANGE));

        // Load stats
        SwingWorker<Void, Void> sw = new SwingWorker<>() {
            int today, total, pending;
            @Override protected Void doInBackground() {
                List<Appointment> all = apptService.getByDoctor(doctor.getId());
                java.sql.Date today = new java.sql.Date(System.currentTimeMillis());
                this.today = (int) all.stream().filter(a -> today.equals(a.getAppointmentDate())).count();
                this.total = all.size();
                this.pending = (int) all.stream().filter(a -> a.getAppointmentStatus() == Appointment.Status.PENDING).count();
                return null;
            }
            @Override protected void done() {
                try { get(); todayVal.setText(String.valueOf(today)); totalVal.setText(String.valueOf(total)); pendingVal.setText(String.valueOf(pending)); }
                catch (Exception ignored) {}
            }
        };
        sw.execute();

        p.add(hdr,   BorderLayout.NORTH);
        p.add(cards, BorderLayout.CENTER);
        return p;
    }

    // ── Appointments Panel ───────────────────────────────────────
    private JPanel buildAppointmentsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppColors.LIGHT_GRAY);
        p.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JLabel title = new JLabel("My Appointments");
        title.setFont(AppFonts.HEADING_LG); title.setForeground(AppColors.TEXT_HEADING);
        JLabel sub = new JLabel("Review, approve, and manage patient appointments");
        sub.setFont(AppFonts.SUBHEADING); sub.setForeground(AppColors.TEXT_MUTED);
        JButton refreshBtn = UIHelper.outlineButton("Refresh");

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false); hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        JPanel tp = new JPanel(); tp.setOpaque(false); tp.setLayout(new BoxLayout(tp, BoxLayout.Y_AXIS));
        tp.add(title); tp.add(sub);
        hdr.add(tp, BorderLayout.WEST); hdr.add(refreshBtn, BorderLayout.EAST);

        String[] cols = {"ID", "Patient", "Date", "Time", "Symptoms", "Status", "Emergency", "Actions"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 7; }
        };
        JTable table = UIHelper.styledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(200);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);
        table.getColumnModel().getColumn(7).setPreferredWidth(250);

        // Colored status column
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel && v != null) { setForeground(AppColors.statusColor(v.toString())); setBackground(r % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC)); }
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12)); setFont(AppFonts.SMALL_BOLD); return this;
            }
        });

        // Action buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        JButton approveBtn = UIHelper.successButton("Approve");
        JButton rejectBtn  = UIHelper.dangerButton("Reject");
        JButton completeBtn= UIHelper.tealButton("Complete");
        JButton rxBtn      = UIHelper.outlineButton("Prescribe");
        actionPanel.add(approveBtn); actionPanel.add(rejectBtn);
        actionPanel.add(completeBtn); actionPanel.add(rxBtn);

        table.getColumn("Actions").setCellRenderer((t, v, sel, foc, r, c) -> { actionPanel.setBackground(r%2==0?Color.WHITE:new Color(0xF8FAFC)); return actionPanel; });
        table.getColumn("Actions").setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            int row;
            public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) { row=r; return actionPanel; }
            public Object getCellEditorValue() { return "actions"; }
            { approveBtn.addActionListener(e->{ fireEditingStopped(); updateApptStatus(model,row,"Approved"); });
              rejectBtn.addActionListener(e->{ fireEditingStopped(); updateApptStatus(model,row,"Rejected"); });
              completeBtn.addActionListener(e->{ fireEditingStopped(); updateApptStatus(model,row,"Completed"); });
              rxBtn.addActionListener(e->{ fireEditingStopped(); showPrescriptionDialog((int)model.getValueAt(row,0), model.getValueAt(row,1).toString()); }); }
        });

        Runnable loadData = () -> {
            SwingWorker<List<Appointment>, Void> sw = new SwingWorker<>() {
                @Override protected List<Appointment> doInBackground() { return apptService.getByDoctor(doctor.getId()); }
                @Override protected void done() {
                    try {
                        List<Appointment> list = get();
                        model.setRowCount(0);
                        for (Appointment a : list) {
                            model.addRow(new Object[]{ a.getAppointmentId(), a.getPatientName(),
                                a.getAppointmentDate(), a.getAppointmentTime(),
                                a.getSymptoms(), a.getAppointmentStatus().display(),
                                a.isEmergency() ? "EMERGENCY" : "No", "actions" });
                        }
                    } catch (Exception ignored) {}
                }
            };
            sw.execute();
        };
        refreshBtn.addActionListener(e -> loadData.run());
        loadData.run();

        JScrollPane scroll = UIHelper.scrollArea(table);
        p.add(hdr,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ── Emergency Panel ──────────────────────────────────────────
    private JPanel buildEmergencyPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppColors.LIGHT_GRAY);
        p.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        JLabel title = new JLabel("Emergency Queue");
        title.setFont(AppFonts.HEADING_LG); title.setForeground(AppColors.RED);
        JLabel sub = new JLabel("High-priority emergency appointments (PriorityQueue sorted by severity)");
        sub.setFont(AppFonts.SUBHEADING); sub.setForeground(AppColors.TEXT_MUTED);
        JPanel hdr = new JPanel(); hdr.setOpaque(false); hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        hdr.add(title); hdr.add(sub);

        String[] cols = {"Priority", "Patient", "Date", "Time", "Symptoms"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = UIHelper.styledTable(model);

        SwingWorker<PriorityQueue<Appointment>, Void> sw = new SwingWorker<>() {
            @Override protected PriorityQueue<Appointment> doInBackground() { return apptService.getEmergencyQueue(doctor.getId()); }
            @Override protected void done() {
                try {
                    PriorityQueue<Appointment> q = get();
                    model.setRowCount(0);
                    int priority = 1;
                    while (!q.isEmpty()) {
                        Appointment a = q.poll();
                        model.addRow(new Object[]{ "P" + priority++, a.getPatientName(), a.getAppointmentDate(), a.getAppointmentTime(), a.getSymptoms() });
                    }
                } catch (Exception ignored) {}
            }
        };
        sw.execute();

        p.add(hdr, BorderLayout.NORTH);
        p.add(UIHelper.scrollArea(table), BorderLayout.CENTER);
        return p;
    }

    // ── Profile Panel ────────────────────────────────────────────
    private JPanel buildProfilePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppColors.LIGHT_GRAY);
        p.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        JLabel title = new JLabel("My Profile");
        title.setFont(AppFonts.HEADING_LG); title.setForeground(AppColors.TEXT_HEADING);

        JPanel card = UIHelper.card(null);
        card.setLayout(new GridLayout(0, 2, 16, 14));
        card.setBorder(BorderFactory.createCompoundBorder(card.getBorder(), BorderFactory.createEmptyBorder(24, 24, 24, 24)));
        addField(card, "Name",            doctor.getDoctorName());
        addField(card, "Specialization",  doctor.getSpecialization());
        addField(card, "Experience",      doctor.getExperience() + " years");
        addField(card, "Consultation Fee","₹ " + (int)doctor.getConsultationFee());
        addField(card, "Phone",           doctor.getPhone());
        addField(card, "Email",           doctor.getEmail());
        addField(card, "Qualification",   doctor.getQualification() != null ? doctor.getQualification() : "—");
        addField(card, "Status",          doctor.getAvailabilityStatus());

        p.add(title, BorderLayout.NORTH);
        p.add(card,  BorderLayout.CENTER);
        return p;
    }

    private void addField(JPanel panel, String label, String value) {
        JLabel lbl = UIHelper.formLabel(label + ":");
        JLabel val = new JLabel(value);
        val.setFont(AppFonts.BODY);
        val.setForeground(AppColors.TEXT_BODY);
        panel.add(lbl); panel.add(val);
    }

    private void updateApptStatus(DefaultTableModel model, int row, String status) {
        int id = (int) model.getValueAt(row, 0);
        SwingWorker<Boolean, Void> sw = new SwingWorker<>() {
            @Override protected Boolean doInBackground() { return apptService.updateStatus(id, status); }
            @Override protected void done() {
                try {
                    if (get()) {
                        model.setValueAt(status, row, 5);
                        UIHelper.showSuccess(DoctorDashboard.this, "Appointment " + status.toLowerCase() + ".");
                    }
                } catch (Exception ex) { UIHelper.showError(DoctorDashboard.this, ex.getMessage()); }
            }
        };
        sw.execute();
    }

    private void showPrescriptionDialog(int appointmentId, String patientName) {
        JDialog dlg = new JDialog(this, "Add Prescription — " + patientName, true);
        dlg.setSize(500, 420); UIHelper.centerOnScreen(dlg);
        JPanel panel = new JPanel(); panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel title = new JLabel("Prescription for " + patientName);
        title.setFont(AppFonts.HEADING_MD); title.setForeground(AppColors.TEXT_HEADING); title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title); panel.add(Box.createVerticalStrut(20));

        JTextArea medArea = UIHelper.styledTextArea(4, 30);
        JTextArea notesArea = UIHelper.styledTextArea(3, 30);
        JTextField nextVisitField = UIHelper.styledTextField(null);
        nextVisitField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        panel.add(UIHelper.formLabel("Medicines / Dosage *")); panel.add(Box.createVerticalStrut(4));
        panel.add(UIHelper.scrollArea(medArea)); panel.add(Box.createVerticalStrut(14));
        panel.add(UIHelper.formLabel("Doctor Notes")); panel.add(Box.createVerticalStrut(4));
        panel.add(UIHelper.scrollArea(notesArea)); panel.add(Box.createVerticalStrut(14));
        panel.add(UIHelper.formLabel("Next Visit Date (YYYY-MM-DD)")); panel.add(Box.createVerticalStrut(4));
        panel.add(nextVisitField); panel.add(Box.createVerticalStrut(16));

        JLabel errLbl = new JLabel(" "); errLbl.setFont(AppFonts.SMALL); errLbl.setForeground(AppColors.RED); errLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(errLbl);

        JButton saveBtn = UIHelper.primaryButton("Save Prescription");
        saveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBtn.addActionListener(e -> {
            String meds  = medArea.getText().trim();
            String notes = notesArea.getText().trim();
            String nv    = nextVisitField.getText().trim();
            if (meds.isEmpty()) { errLbl.setText("⚠ Medicines field is required."); return; }
            try {
                java.sql.Date nvDate = nv.isEmpty() ? null : java.sql.Date.valueOf(nv);
                Prescription rx = new Prescription(appointmentId, meds, notes, nvDate);
                rxService.addPrescription(rx);
                apptService.updateStatus(appointmentId, "Completed");
                UIHelper.showSuccess(dlg, "Prescription saved. Appointment marked completed.");
                dlg.dispose();
            } catch (Exception ex) { errLbl.setText("⚠ " + ex.getMessage()); }
        });
        panel.add(saveBtn);
        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    private void toggleAvailability(JButton btn) {
        String[] opts = {"Available", "Unavailable", "On Leave"};
        String chosen = (String) JOptionPane.showInputDialog(this, "Set your availability:", "Availability",
            JOptionPane.QUESTION_MESSAGE, null, opts, doctor.getAvailabilityStatus());
        if (chosen != null) {
            doctorService.updateAvailability(doctor.getId(), chosen);
            doctor.setAvailabilityStatus(chosen);
            btn.setText(chosen);
            btn.setForeground(AppColors.availabilityColor(chosen));
        }
    }

    private JPanel drStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.WHITE); g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                g2.setColor(accent); g2.fillRoundRect(0,0,4,getHeight(),4,4); g2.dispose();
            }
        };
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel lbl = new JLabel(label); lbl.setFont(AppFonts.SMALL_BOLD); lbl.setForeground(AppColors.TEXT_MUTED);
        valueLabel.setFont(AppFonts.STAT_NUMBER); valueLabel.setForeground(accent);
        card.add(lbl, BorderLayout.NORTH); card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void logout() {
        if (UIHelper.confirm(this, "Logout from MediSlot?")) {
            SessionManager.getInstance().logout();
            dispose();
            new LoginScreen().setVisible(true);
        }
    }
}
