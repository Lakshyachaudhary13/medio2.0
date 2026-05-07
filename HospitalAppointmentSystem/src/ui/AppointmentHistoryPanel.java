package ui;

import exception.AppointmentException;
import model.Appointment;
import model.Patient;
import service.AppointmentService;
import util.AppColors;
import util.AppFonts;
import util.SessionManager;
import util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Patient appointment history with cancel action and status filter.
 */
public class AppointmentHistoryPanel extends JPanel {
    private final AppointmentService apptService = new AppointmentService();
    private final Patient patient = SessionManager.getInstance().getPatient();

    private JTable            table;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private List<Appointment> currentList;

    public AppointmentHistoryPanel() {
        setBackground(AppColors.LIGHT_GRAY);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        JLabel title = new JLabel("My Appointments");
        title.setFont(AppFonts.HEADING_LG);
        title.setForeground(AppColors.TEXT_HEADING);
        JLabel sub = new JLabel("View and manage your appointment history");
        sub.setFont(AppFonts.SUBHEADING);
        sub.setForeground(AppColors.TEXT_MUTED);
        JPanel tp = new JPanel(); tp.setOpaque(false); tp.setLayout(new BoxLayout(tp, BoxLayout.Y_AXIS));
        tp.add(title); tp.add(sub);
        JButton refreshBtn = UIHelper.outlineButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        header.add(tp, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        statusFilter = UIHelper.styledCombo(new String[]{"All", "Pending", "Approved", "Rejected", "Completed", "Cancelled"});
        statusFilter.setPreferredSize(new Dimension(160, 36));
        statusFilter.addActionListener(e -> filterByStatus());
        toolbar.add(UIHelper.formLabel("Filter by Status:"));
        toolbar.add(statusFilter);

        String[] cols = {"ID", "Doctor", "Specialization", "Date", "Time", "Status", "Emergency", "Fee (₹)", "Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 8; }
        };
        table = UIHelper.styledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);
        table.getColumnModel().getColumn(7).setPreferredWidth(70);
        table.getColumnModel().getColumn(8).setPreferredWidth(90);

        // Color status column
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel && v != null) {
                    setForeground(AppColors.statusColor(v.toString()));
                    setBackground(r % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setFont(AppFonts.SMALL_BOLD);
                return this;
            }
        });

        // Cancel button renderer/editor
        table.getColumn("Action").setCellRenderer((t, v, sel, foc, r, c) -> {
            String status = tableModel.getValueAt(r, 5).toString();
            JButton btn = UIHelper.dangerButton("Cancel");
            btn.setEnabled(!status.equals("Completed") && !status.equals("Cancelled") && !status.equals("Rejected"));
            btn.setBackground(r % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
            return btn;
        });
        table.getColumn("Action").setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            int row;
            JButton btn = UIHelper.dangerButton("Cancel");
            { btn.addActionListener(e -> { fireEditingStopped(); cancelAppointment(row); }); }
            public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) { row = r; return btn; }
            public Object getCellEditorValue() { return "cancel"; }
        });

        JScrollPane scroll = UIHelper.scrollArea(table);
        JPanel topPanel = new JPanel(); topPanel.setOpaque(false); topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(header); topPanel.add(toolbar);
        add(topPanel, BorderLayout.NORTH);
        add(scroll,   BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<List<Appointment>, Void> sw = new SwingWorker<>() {
            @Override protected List<Appointment> doInBackground() { return apptService.getByPatient(patient.getId()); }
            @Override protected void done() {
                try {
                    currentList = get();
                    filterByStatus();
                } catch (Exception ex) { UIHelper.showError(AppointmentHistoryPanel.this, ex.getMessage()); }
            }
        };
        sw.execute();
    }

    private void filterByStatus() {
        if (currentList == null) return;
        String filter = (String) statusFilter.getSelectedItem();
        List<Appointment> filtered = new java.util.ArrayList<>();
        for (Appointment a : currentList) {
            if ("All".equals(filter) || a.getAppointmentStatus().display().equals(filter)) {
                filtered.add(a);
            }
        }
        renderTable(filtered);
    }

    private void renderTable(List<Appointment> list) {
        tableModel.setRowCount(0);
        for (Appointment a : list) {
            tableModel.addRow(new Object[]{
                a.getAppointmentId(), a.getDoctorName(), a.getSpecialization(),
                a.getAppointmentDate(), a.getAppointmentTime(),
                a.getAppointmentStatus().display(),
                a.isEmergency() ? "YES" : "No",
                String.format("%.0f", a.getConsultationFee()),
                "cancel"
            });
        }
    }

    private void cancelAppointment(int row) {
        int id = (int) tableModel.getValueAt(row, 0);
        if (!UIHelper.confirm(this, "Cancel this appointment? This action cannot be undone.")) return;
        SwingWorker<Boolean, Void> sw = new SwingWorker<>() {
            @Override protected Boolean doInBackground() throws AppointmentException {
                return apptService.cancelAppointment(id, patient.getId());
            }
            @Override protected void done() {
                try {
                    if (get()) {
                        UIHelper.showSuccess(AppointmentHistoryPanel.this, "Appointment cancelled.");
                        refresh();
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UIHelper.showError(AppointmentHistoryPanel.this, cause.getMessage());
                }
            }
        };
        sw.execute();
    }
}
