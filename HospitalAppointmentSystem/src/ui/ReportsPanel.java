package ui;

import model.Appointment;
import service.AppointmentService;
import service.DoctorService;
import service.PatientService;
import util.AppColors;
import util.AppFonts;
import util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;

/**
 * Admin reports panel — analytics, revenue, appointment statistics.
 */
public class ReportsPanel extends JPanel {
    private final AppointmentService apptService   = new AppointmentService();
    private final DoctorService      doctorService = new DoctorService();
    private final PatientService     patientService= new PatientService();

    private JLabel totalApptLbl, completedLbl, pendingLbl, revenueLbl;
    private JTable statusTable;
    private DefaultTableModel statusModel;

    public ReportsPanel() {
        setBackground(AppColors.LIGHT_GRAY);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));
        JLabel title = new JLabel("Reports & Analytics");
        title.setFont(AppFonts.HEADING_LG);
        title.setForeground(AppColors.TEXT_HEADING);
        JLabel sub = new JLabel("Hospital performance metrics and appointment analytics");
        sub.setFont(AppFonts.SUBHEADING);
        sub.setForeground(AppColors.TEXT_MUTED);
        JPanel tp = new JPanel(); tp.setOpaque(false); tp.setLayout(new BoxLayout(tp, BoxLayout.Y_AXIS));
        tp.add(title); tp.add(sub);
        JButton refreshBtn = UIHelper.primaryButton("Refresh Report");
        refreshBtn.addActionListener(e -> refresh());
        header.add(tp, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);

        // Summary cards row
        JPanel summaryRow = new JPanel(new GridLayout(1, 4, 16, 0));
        summaryRow.setOpaque(false);
        totalApptLbl = new JLabel("—"); completedLbl = new JLabel("—");
        pendingLbl   = new JLabel("—"); revenueLbl   = new JLabel("—");
        summaryRow.add(reportCard("Total Appointments", totalApptLbl, AppColors.PRIMARY));
        summaryRow.add(reportCard("Completed",          completedLbl, AppColors.GREEN));
        summaryRow.add(reportCard("Pending",            pendingLbl,   AppColors.YELLOW));
        summaryRow.add(reportCard("Total Revenue",      revenueLbl,   AppColors.TEAL));

        // Status breakdown table
        JLabel tableTitle = new JLabel("Appointment Status Breakdown");
        tableTitle.setFont(AppFonts.HEADING_SM);
        tableTitle.setForeground(AppColors.TEXT_HEADING);
        tableTitle.setBorder(BorderFactory.createEmptyBorder(28, 0, 12, 0));

        String[] cols = {"Status", "Count", "Percentage"};
        statusModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        statusTable = UIHelper.styledTable(statusModel);
        JScrollPane scroll = UIHelper.scrollArea(statusTable);
        scroll.setPreferredSize(new Dimension(500, 200));

        // Revenue by doctor table
        JLabel drTitle = new JLabel("Revenue by Doctor");
        drTitle.setFont(AppFonts.HEADING_SM);
        drTitle.setForeground(AppColors.TEXT_HEADING);
        drTitle.setBorder(BorderFactory.createEmptyBorder(28, 0, 12, 0));

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(summaryRow);
        center.add(tableTitle);
        center.add(scroll);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<Map<String, Object>, Void> worker = new SwingWorker<>() {
            int total, completed, pending;
            double revenue;
            Map<String, Integer> statusCounts = new LinkedHashMap<>();

            @Override protected Map<String, Object> doInBackground() {
                List<Appointment> all = apptService.getAll();
                total = all.size();
                for (Appointment a : all) {
                    String s = a.getAppointmentStatus().display();
                    statusCounts.merge(s, 1, Integer::sum);
                }
                completed = statusCounts.getOrDefault("Completed", 0);
                pending   = statusCounts.getOrDefault("Pending", 0);
                revenue   = apptService.getTotalRevenue();
                return Collections.emptyMap();
            }

            @Override protected void done() {
                try {
                    get();
                    totalApptLbl.setText(String.valueOf(total));
                    completedLbl.setText(String.valueOf(completed));
                    pendingLbl.setText(String.valueOf(pending));
                    NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
                    revenueLbl.setText(nf.format(revenue));

                    statusModel.setRowCount(0);
                    for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
                        double pct = total > 0 ? (entry.getValue() * 100.0 / total) : 0;
                        statusModel.addRow(new Object[]{
                            entry.getKey(),
                            entry.getValue(),
                            String.format("%.1f%%", pct)
                        });
                    }
                } catch (Exception ex) {
                    UIHelper.showError(ReportsPanel.this, "Failed to load report: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private JPanel reportCard(String label, JLabel valueLabel, Color accent) {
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
        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }
}
