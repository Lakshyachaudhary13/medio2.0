package ui;

import model.Appointment;
import service.AppointmentService;
import service.DoctorService;
import util.AppColors;
import util.AppFonts;
import util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

/**
 * Admin view of all appointments with filter controls.
 */
public class AllAppointmentsPanel extends JPanel {
    private final AppointmentService apptService   = new AppointmentService();
    private final DoctorService      doctorService = new DoctorService();

    private JTable            table;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JTextField        dateFromField, dateToField;

    public AllAppointmentsPanel() {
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
        JLabel title = new JLabel("All Appointments");
        title.setFont(AppFonts.HEADING_LG);
        title.setForeground(AppColors.TEXT_HEADING);
        JLabel sub = new JLabel("View and manage all hospital appointments");
        sub.setFont(AppFonts.SUBHEADING);
        sub.setForeground(AppColors.TEXT_MUTED);
        JPanel tp = new JPanel(); tp.setOpaque(false); tp.setLayout(new BoxLayout(tp, BoxLayout.Y_AXIS));
        tp.add(title); tp.add(sub);
        header.add(tp, BorderLayout.WEST);

        // Filters
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        statusFilter = UIHelper.styledCombo(new String[]{"All", "Pending", "Approved", "Rejected", "Completed", "Cancelled"});
        statusFilter.setPreferredSize(new Dimension(150, 36));
        filters.add(UIHelper.formLabel("Status:"));
        filters.add(statusFilter);

        dateFromField = UIHelper.styledTextField(null);
        dateFromField.setPreferredSize(new Dimension(120, 36));
        dateFromField.setToolTipText("YYYY-MM-DD");
        filters.add(UIHelper.formLabel("From:"));
        filters.add(dateFromField);

        dateToField = UIHelper.styledTextField(null);
        dateToField.setPreferredSize(new Dimension(120, 36));
        dateToField.setToolTipText("YYYY-MM-DD");
        filters.add(UIHelper.formLabel("To:"));
        filters.add(dateToField);

        JButton filterBtn = UIHelper.primaryButton("Apply Filter");
        filterBtn.addActionListener(e -> applyFilter());
        JButton resetBtn = UIHelper.outlineButton("Reset");
        resetBtn.addActionListener(e -> { statusFilter.setSelectedIndex(0);
            dateFromField.setText(""); dateToField.setText(""); refresh(); });
        filters.add(filterBtn);
        filters.add(resetBtn);

        // Table
        String[] cols = {"ID", "Patient", "Doctor", "Specialization", "Date", "Time", "Status", "Emergency", "Fee (₹)"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = UIHelper.styledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(100);
        table.getColumnModel().getColumn(7).setPreferredWidth(70);
        table.getColumnModel().getColumn(8).setPreferredWidth(80);

        // Color status column
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel && v != null) {
                    setForeground(AppColors.statusColor(v.toString()));
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setFont(AppFonts.SMALL_BOLD);
                return this;
            }
        });

        JScrollPane scroll = UIHelper.scrollArea(table);

        JPanel topPanel = new JPanel(); topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(header); topPanel.add(filters);
        add(topPanel, BorderLayout.NORTH);
        add(scroll,   BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<List<Appointment>, Void> worker = new SwingWorker<>() {
            @Override protected List<Appointment> doInBackground() { return apptService.getAll(); }
            @Override protected void done() {
                try { renderTable(get()); }
                catch (Exception ex) { UIHelper.showError(AllAppointmentsPanel.this, ex.getMessage()); }
            }
        };
        worker.execute();
    }

    private void applyFilter() {
        String status = (String) statusFilter.getSelectedItem();
        String from   = dateFromField.getText().trim();
        String to     = dateToField.getText().trim();
        SwingWorker<List<Appointment>, Void> worker = new SwingWorker<>() {
            @Override protected List<Appointment> doInBackground() {
                return apptService.filter("All".equals(status) ? null : status, from, to, null);
            }
            @Override protected void done() {
                try { renderTable(get()); }
                catch (Exception ex) { UIHelper.showError(AllAppointmentsPanel.this, ex.getMessage()); }
            }
        };
        worker.execute();
    }

    private void renderTable(List<Appointment> list) {
        tableModel.setRowCount(0);
        for (Appointment a : list) {
            tableModel.addRow(new Object[]{
                a.getAppointmentId(),
                a.getPatientName(),
                a.getDoctorName(),
                a.getSpecialization(),
                a.getAppointmentDate(),
                a.getAppointmentTime(),
                a.getAppointmentStatus().display(),
                a.isEmergency() ? "YES" : "No",
                String.format("%.0f", a.getConsultationFee())
            });
        }
    }
}
