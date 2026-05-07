package ui;

import service.AppointmentService;
import service.DoctorService;
import service.PatientService;
import util.AppColors;
import util.AppFonts;
import util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Admin home dashboard panel with stat cards and recent activity.
 */
public class AdminHomePanel extends JPanel {
    private final DoctorService      doctorService      = new DoctorService();
    private final PatientService     patientService     = new PatientService();
    private final AppointmentService appointmentService = new AppointmentService();
    private final AdminDashboard     parent;

    // Stat cards
    private JLabel totalDoctorsVal, totalPatientsVal, todayApptVal, revenueVal, pendingVal;

    public AdminHomePanel(AdminDashboard parent) {
        this.parent = parent;
        setBackground(AppColors.LIGHT_GRAY);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        buildUI();
        refresh();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard");
        title.setFont(AppFonts.HEADING_LG);
        title.setForeground(AppColors.TEXT_HEADING);
        String admin = SessionManager.getInstance().getAdmin().getDisplayName();
        JLabel subtitle = new JLabel("Welcome back, " + admin + ". Here's what's happening today.");
        subtitle.setFont(AppFonts.SUBHEADING);
        subtitle.setForeground(AppColors.TEXT_MUTED);
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);
        header.add(titlePanel, BorderLayout.WEST);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        // Stat cards grid (5 cards)
        JPanel cardsPanel = new JPanel(new GridLayout(1, 5, 16, 0));
        cardsPanel.setOpaque(false);

        totalDoctorsVal  = new JLabel("—");
        totalPatientsVal = new JLabel("—");
        todayApptVal     = new JLabel("—");
        revenueVal       = new JLabel("—");
        pendingVal       = new JLabel("—");

        cardsPanel.add(statCard("Total Doctors",   totalDoctorsVal,  AppColors.PRIMARY,  "👨‍⚕️", "Manage Doctors"));
        cardsPanel.add(statCard("Total Patients",  totalPatientsVal, AppColors.TEAL,     "🧑‍🤝‍🧑", "View Patients"));
        cardsPanel.add(statCard("Today's Appts",   todayApptVal,     AppColors.ORANGE,   "📅", "Appointments"));
        cardsPanel.add(statCard("Pending Review",  pendingVal,       AppColors.YELLOW,   "⏳", "Appointments"));
        cardsPanel.add(statCard("Total Revenue",   revenueVal,       AppColors.GREEN,    "₹",  "Reports"));

        // Quick actions
        JPanel actionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actionsRow.setOpaque(false);
        actionsRow.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));

        JLabel actTitle = new JLabel("Quick Actions");
        actTitle.setFont(AppFonts.HEADING_SM);
        actTitle.setForeground(AppColors.TEXT_HEADING);

        JButton addDocBtn = makeQuickAction("Add Doctor", AppColors.PRIMARY);
        addDocBtn.addActionListener(e -> parent.navigateTo("doctors"));
        JButton viewApptBtn = makeQuickAction("View Appointments", AppColors.TEAL);
        viewApptBtn.addActionListener(e -> parent.navigateTo("appointments"));
        JButton reportsBtn = makeQuickAction("Generate Report", AppColors.GREEN);
        reportsBtn.addActionListener(e -> parent.navigateTo("reports"));

        actionsRow.add(addDocBtn);
        actionsRow.add(viewApptBtn);
        actionsRow.add(reportsBtn);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(cardsPanel);

        JLabel actLabel = new JLabel("Quick Actions");
        actLabel.setFont(AppFonts.HEADING_SM);
        actLabel.setForeground(AppColors.TEXT_HEADING);
        actLabel.setBorder(BorderFactory.createEmptyBorder(28, 0, 12, 0));
        center.add(actLabel);
        center.add(actionsRow);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<int[], Void> worker = new SwingWorker<>() {
            private int docs, patients, today, pending;
            private double revenue;
            @Override protected int[] doInBackground() {
                docs     = doctorService.getTotalCount();
                patients = patientService.getTotalCount();
                today    = appointmentService.getTodayCount();
                pending  = appointmentService.getPendingCount();
                revenue  = appointmentService.getTotalRevenue();
                return new int[]{docs, patients, today, pending};
            }
            @Override protected void done() {
                try {
                    get();
                    totalDoctorsVal.setText(String.valueOf(docs));
                    totalPatientsVal.setText(String.valueOf(patients));
                    todayApptVal.setText(String.valueOf(today));
                    pendingVal.setText(String.valueOf(pending));
                    NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
                    revenueVal.setText(nf.format(revenue));
                } catch (Exception ignored) {}
            }
        };
        worker.execute();
    }

    private JPanel statCard(String label, JLabel valueLabel, Color accent, String icon, String nav) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = new JLabel(icon + "  " + label);
        iconLabel.setFont(AppFonts.SMALL_BOLD);
        iconLabel.setForeground(AppColors.TEXT_MUTED);

        valueLabel.setFont(AppFonts.STAT_NUMBER);
        valueLabel.setForeground(accent);

        card.add(iconLabel,   BorderLayout.NORTH);
        card.add(valueLabel,  BorderLayout.CENTER);
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                parent.navigateTo(nav.toLowerCase().replace(" ", ""));
            }
        });
        return card;
    }

    private JButton makeQuickAction(String text, Color color) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? color.darker() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(AppFonts.BUTTON);
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(180, 42));
        return btn;
    }
}
