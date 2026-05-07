package ui;

import service.AppointmentService;
import service.DoctorService;
import service.PatientService;
import util.AppColors;
import util.AppFonts;
import util.SessionManager;
import util.UIHelper;

import javax.swing.*;
import java.awt.*;

/**
 * Admin main window with sidebar navigation and card-based dashboard.
 * Demonstrates CardLayout, BorderLayout, custom painting.
 */
public class AdminDashboard extends JFrame {
    private final DoctorService      doctorService      = new DoctorService();
    private final PatientService     patientService     = new PatientService();
    private final AppointmentService appointmentService = new AppointmentService();

    private JPanel contentArea;
    private CardLayout cardLayout;

    // Panels
    private AdminHomePanel    homePanel;
    private ManageDoctorsPanel doctorsPanel;
    private AllPatientsPanel  patientsPanel;
    private AllAppointmentsPanel apptPanel;
    private ReportsPanel      reportsPanel;

    public AdminDashboard() {
        setTitle("MediSlot — Admin Dashboard");
        setSize(1280, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 650));
        UIHelper.centerOnScreen(this);
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);

        // Content area
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(AppColors.LIGHT_GRAY);

        homePanel     = new AdminHomePanel(this);
        doctorsPanel  = new ManageDoctorsPanel();
        patientsPanel = new AllPatientsPanel();
        apptPanel     = new AllAppointmentsPanel();
        reportsPanel  = new ReportsPanel();

        contentArea.add(homePanel,    "home");
        contentArea.add(doctorsPanel, "doctors");
        contentArea.add(patientsPanel,"patients");
        contentArea.add(apptPanel,    "appointments");
        contentArea.add(reportsPanel, "reports");

        add(contentArea, BorderLayout.CENTER);
        cardLayout.show(contentArea, "home");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(AppColors.SIDEBAR_BG);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(240, Integer.MAX_VALUE));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));
        JLabel logoLbl = new JLabel("✚ MediSlot");
        logoLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logoLbl.setForeground(Color.WHITE);
        JLabel roleLbl = new JLabel("Administrator");
        roleLbl.setFont(AppFonts.SMALL);
        roleLbl.setForeground(AppColors.SIDEBAR_HEADING);
        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.add(logoLbl);
        logoPanel.add(roleLbl);
        header.add(logoPanel, BorderLayout.CENTER);

        sidebar.add(header);
        sidebar.add(sidebarDivider());

        // Navigation items
        String admin = SessionManager.getInstance().getAdmin().getDisplayName();
        sidebar.add(sectionLabel("MAIN MENU"));
        sidebar.add(navItem("Dashboard",     "home",          "⬛"));
        sidebar.add(navItem("Manage Doctors","doctors",       "👨‍⚕️"));
        sidebar.add(navItem("All Patients",  "patients",      "🧑‍🤝‍🧑"));
        sidebar.add(navItem("Appointments",  "appointments",  "📅"));
        sidebar.add(navItem("Reports",       "reports",       "📊"));

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(sidebarDivider());

        // User info + logout
        JPanel userPanel = new JPanel(new BorderLayout(10, 0));
        userPanel.setOpaque(false);
        userPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel avatar = new JLabel("A");
        avatar.setFont(AppFonts.BODY_BOLD);
        avatar.setForeground(Color.WHITE);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(34, 34));
        avatar.setBackground(AppColors.PRIMARY);
        avatar.setOpaque(true);
        JLabel nameL = new JLabel(admin);
        nameL.setFont(AppFonts.BODY_BOLD);
        nameL.setForeground(Color.WHITE);
        JLabel roleL = new JLabel("Admin");
        roleL.setFont(AppFonts.SMALL);
        roleL.setForeground(AppColors.SIDEBAR_HEADING);
        JPanel namePanel = new JPanel();
        namePanel.setOpaque(false);
        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
        namePanel.add(nameL);
        namePanel.add(roleL);
        userPanel.add(avatar, BorderLayout.WEST);
        userPanel.add(namePanel, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(AppFonts.SMALL_BOLD);
        logoutBtn.setForeground(AppColors.RED);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> logout());
        userPanel.add(logoutBtn, BorderLayout.EAST);
        sidebar.add(userPanel);

        return sidebar;
    }

    private JButton navItem(String label, String card, String icon) {
        JButton btn = new JButton(icon + "  " + label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                if (getModel().isRollover()) {
                    g2.setColor(AppColors.SIDEBAR_HOVER);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
                g2.dispose();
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
            // Refresh panels on navigate
            switch (card) {
                case "doctors":      doctorsPanel.refresh(); break;
                case "patients":     patientsPanel.refresh(); break;
                case "appointments": apptPanel.refresh(); break;
                case "home":         homePanel.refresh(); break;
                case "reports":      reportsPanel.refresh(); break;
            }
        });
        return btn;
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(AppColors.SIDEBAR_HEADING);
        lbl.setBorder(BorderFactory.createEmptyBorder(20, 24, 6, 20));
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return lbl;
    }

    private JSeparator sidebarDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x1E293B));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    public void navigateTo(String card) {
        cardLayout.show(contentArea, card);
    }

    private void logout() {
        if (UIHelper.confirm(this, "Are you sure you want to logout?")) {
            SessionManager.getInstance().logout();
            dispose();
            new LoginScreen().setVisible(true);
        }
    }
}
