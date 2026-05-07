package ui;

import model.Appointment;
import model.Patient;
import service.AppointmentService;
import util.AppColors;
import util.AppFonts;
import util.SessionManager;
import util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Patient main dashboard with navigation to booking, history, prescriptions, profile.
 */
public class PatientDashboard extends JFrame {
    private final AppointmentService apptService = new AppointmentService();
    private final Patient patient = SessionManager.getInstance().getPatient();

    private JPanel     contentArea;
    private CardLayout cardLayout;

    // Sub-panels
    private PatientHomePanel       homePanel;
    private BookAppointmentPanel   bookPanel;
    private AppointmentHistoryPanel historyPanel;
    private PatientPrescriptionPanel rxPanel;
    private PatientProfilePanel    profilePanel;

    public PatientDashboard() {
        setTitle("MediSlot — Patient Dashboard");
        setSize(1200, 740);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 600));
        UIHelper.centerOnScreen(this);
        buildUI();
        // Start appointment reminder check
        startReminderThread();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);

        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(AppColors.LIGHT_GRAY);

        homePanel    = new PatientHomePanel(this);
        bookPanel    = new BookAppointmentPanel(this);
        historyPanel = new AppointmentHistoryPanel();
        rxPanel      = new PatientPrescriptionPanel();
        profilePanel = new PatientProfilePanel();

        contentArea.add(homePanel,    "home");
        contentArea.add(bookPanel,    "book");
        contentArea.add(historyPanel, "history");
        contentArea.add(rxPanel,      "prescriptions");
        contentArea.add(profilePanel, "profile");

        add(contentArea, BorderLayout.CENTER);
        cardLayout.show(contentArea, "home");
    }

    private JPanel buildSidebar() {
        JPanel sb = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(AppColors.SIDEBAR_BG);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sb.setPreferredSize(new Dimension(240, Integer.MAX_VALUE));
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));

        JPanel hdr = new JPanel();
        hdr.setOpaque(false);
        hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));
        JLabel logoLbl = new JLabel("✚ MediSlot");
        logoLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logoLbl.setForeground(Color.WHITE);
        JLabel roleLbl = new JLabel("Patient Portal");
        roleLbl.setFont(AppFonts.SMALL);
        roleLbl.setForeground(AppColors.SIDEBAR_HEADING);
        hdr.add(logoLbl);
        hdr.add(roleLbl);
        sb.add(hdr);
        sb.add(pSep());

        sb.add(pSection("MAIN MENU"));
        sb.add(pNav("Dashboard",      "home"));
        sb.add(pNav("Book Appointment","book"));
        sb.add(pNav("My Appointments", "history"));
        sb.add(pNav("Prescriptions",   "prescriptions"));
        sb.add(pNav("My Profile",      "profile"));

        sb.add(Box.createVerticalGlue());
        sb.add(pSep());

        // Patient info + logout
        JPanel up = new JPanel(new BorderLayout(8, 0));
        up.setOpaque(false);
        up.setBorder(BorderFactory.createEmptyBorder(12, 20, 16, 20));
        JLabel nameL = new JLabel(patient.getFullName());
        nameL.setFont(AppFonts.BODY_BOLD);
        nameL.setForeground(Color.WHITE);
        JLabel roleL = new JLabel("Patient");
        roleL.setFont(AppFonts.SMALL);
        roleL.setForeground(AppColors.SIDEBAR_HEADING);
        JPanel np = new JPanel();
        np.setOpaque(false);
        np.setLayout(new BoxLayout(np, BoxLayout.Y_AXIS));
        np.add(nameL);
        np.add(roleL);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(AppFonts.SMALL_BOLD);
        logoutBtn.setForeground(AppColors.RED);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> logout());
        up.add(np, BorderLayout.WEST);
        up.add(logoutBtn, BorderLayout.EAST);
        sb.add(up);
        return sb;
    }

    private JButton pNav(String label, String card) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                if (getModel().isRollover()) {
                    g.setColor(AppColors.SIDEBAR_HOVER);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                super.paintComponent(g);
            }
        };
        btn.setFont(AppFonts.SIDEBAR_ITEM);
        btn.setForeground(AppColors.SIDEBAR_TEXT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 20));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            cardLayout.show(contentArea, card);
            switch (card) {
                case "history":       historyPanel.refresh(); break;
                case "prescriptions": rxPanel.refresh(); break;
                case "home":          homePanel.refresh(); break;
            }
        });
        return btn;
    }

    private JLabel pSection(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(AppColors.SIDEBAR_HEADING);
        l.setBorder(BorderFactory.createEmptyBorder(20, 24, 6, 20));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return l;
    }

    private JSeparator pSep() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(0x1E293B));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    public void navigateTo(String card) {
        cardLayout.show(contentArea, card);
        switch (card) {
            case "history":       historyPanel.refresh(); break;
            case "prescriptions": rxPanel.refresh(); break;
        }
    }

    /** Background thread checking for upcoming appointments — Appointment Reminder. */
    private void startReminderThread() {
        Thread reminderThread = new Thread(() -> {
            try {
                Thread.sleep(3000); // Wait 3s after login
                List<Appointment> appts = apptService.getByPatient(patient.getId());
                java.sql.Date today = new java.sql.Date(System.currentTimeMillis());
                for (Appointment a : appts) {
                    if (today.equals(a.getAppointmentDate()) &&
                            a.getAppointmentStatus() == Appointment.Status.APPROVED) {
                        SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(PatientDashboard.this,
                                "Reminder: You have an approved appointment today with " +
                                a.getDoctorName() + " (" + a.getSpecialization() + ") at " +
                                a.getAppointmentTime() + ".\n\nPlease be at the hospital on time.",
                                "Appointment Reminder",
                                JOptionPane.INFORMATION_MESSAGE)
                        );
                        break;
                    }
                }
            } catch (InterruptedException ignored) {}
        }, "ReminderThread");
        reminderThread.setDaemon(true);
        reminderThread.start();
    }

    private void logout() {
        if (UIHelper.confirm(this, "Are you sure you want to logout?")) {
            SessionManager.getInstance().logout();
            dispose();
            new LoginScreen().setVisible(true);
        }
    }
}
