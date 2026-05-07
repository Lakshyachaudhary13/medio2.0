package ui;

import model.Appointment;
import model.Patient;
import service.AppointmentService;
import util.AppColors;
import util.AppFonts;
import util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Patient home panel with stat cards and quick actions.
 */
public class PatientHomePanel extends JPanel {
    private final AppointmentService apptService = new AppointmentService();
    private final Patient patient = SessionManager.getInstance().getPatient();
    private final PatientDashboard parent;

    private JLabel totalApptLbl, pendingLbl, completedLbl;

    public PatientHomePanel(PatientDashboard parent) {
        this.parent = parent;
        setBackground(AppColors.LIGHT_GRAY);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        buildUI();
        refresh();
    }

    private void buildUI() {
        // Header
        JLabel title = new JLabel("Hello, " + patient.getFullName() + " 👋");
        title.setFont(AppFonts.HEADING_LG);
        title.setForeground(AppColors.TEXT_HEADING);
        JLabel sub = new JLabel("Here's a summary of your healthcare activity");
        sub.setFont(AppFonts.SUBHEADING);
        sub.setForeground(AppColors.TEXT_MUTED);
        JPanel hdr = new JPanel();
        hdr.setOpaque(false);
        hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));
        hdr.add(title);
        hdr.add(Box.createVerticalStrut(4));
        hdr.add(sub);

        // Stat cards
        totalApptLbl = new JLabel("—");
        pendingLbl   = new JLabel("—");
        completedLbl = new JLabel("—");
        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0));
        cards.setOpaque(false);
        cards.add(pStatCard("My Appointments",  totalApptLbl, AppColors.PRIMARY));
        cards.add(pStatCard("Pending / Approved", pendingLbl, AppColors.ORANGE));
        cards.add(pStatCard("Completed",        completedLbl, AppColors.GREEN));

        // Quick actions
        JLabel actTitle = new JLabel("Quick Actions");
        actTitle.setFont(AppFonts.HEADING_SM);
        actTitle.setForeground(AppColors.TEXT_HEADING);
        actTitle.setBorder(BorderFactory.createEmptyBorder(28, 0, 12, 0));

        JPanel actRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actRow.setOpaque(false);
        actRow.add(quickAction("Book Appointment",  AppColors.PRIMARY,  () -> parent.navigateTo("book")));
        actRow.add(quickAction("View History",      AppColors.TEAL,     () -> parent.navigateTo("history")));
        actRow.add(quickAction("My Prescriptions",  AppColors.GREEN,    () -> parent.navigateTo("prescriptions")));

        // Patient info card
        JLabel infoTitle = new JLabel("My Information");
        infoTitle.setFont(AppFonts.HEADING_SM);
        infoTitle.setForeground(AppColors.TEXT_HEADING);
        infoTitle.setBorder(BorderFactory.createEmptyBorder(28, 0, 12, 0));

        JPanel infoCard = new JPanel(new GridLayout(2, 3, 16, 12));
        infoCard.setBackground(Color.WHITE);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(AppColors.BORDER_GRAY, 1, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        addInfo(infoCard, "Age",        String.valueOf(patient.getAge()));
        addInfo(infoCard, "Gender",     patient.getGender());
        addInfo(infoCard, "Blood Group",patient.getBloodGroup() != null && !patient.getBloodGroup().isEmpty() ? patient.getBloodGroup() : "—");
        addInfo(infoCard, "Phone",      patient.getPhone());
        addInfo(infoCard, "Email",      patient.getEmail());
        addInfo(infoCard, "Address",    patient.getAddress() != null && !patient.getAddress().isEmpty() ? patient.getAddress() : "—");

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(cards);
        center.add(actTitle);
        center.add(actRow);
        center.add(infoTitle);
        center.add(infoCard);

        add(hdr,    BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<List<Appointment>, Void> sw = new SwingWorker<>() {
            int total, pendingApproved, completed;
            @Override protected List<Appointment> doInBackground() {
                return apptService.getByPatient(patient.getId());
            }
            @Override protected void done() {
                try {
                    List<Appointment> list = get();
                    total = list.size();
                    pendingApproved = (int) list.stream().filter(a ->
                        a.getAppointmentStatus() == Appointment.Status.PENDING ||
                        a.getAppointmentStatus() == Appointment.Status.APPROVED).count();
                    completed = (int) list.stream().filter(a ->
                        a.getAppointmentStatus() == Appointment.Status.COMPLETED).count();
                    totalApptLbl.setText(String.valueOf(total));
                    pendingLbl.setText(String.valueOf(pendingApproved));
                    completedLbl.setText(String.valueOf(completed));
                } catch (Exception ignored) {}
            }
        };
        sw.execute();
    }

    private JPanel pStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppFonts.SMALL_BOLD);
        lbl.setForeground(AppColors.TEXT_MUTED);
        valueLabel.setFont(AppFonts.STAT_NUMBER);
        valueLabel.setForeground(accent);
        card.add(lbl,        BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JButton quickAction(String label, Color color, Runnable action) {
        JButton btn = new JButton(label) {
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
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private void addInfo(JPanel panel, String label, String value) {
        JPanel cell = new JPanel();
        cell.setOpaque(false);
        cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
        JLabel l = new JLabel(label);
        l.setFont(AppFonts.LABEL);
        l.setForeground(AppColors.TEXT_MUTED);
        JLabel v = new JLabel(value);
        v.setFont(AppFonts.BODY_BOLD);
        v.setForeground(AppColors.TEXT_HEADING);
        cell.add(l);
        cell.add(v);
        panel.add(cell);
    }
}
