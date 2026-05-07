package ui;

import model.Patient;
import service.PatientService;
import util.AppColors;
import util.AppFonts;
import util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Admin panel to view and search all registered patients.
 */
public class AllPatientsPanel extends JPanel {
    private final PatientService patientService = new PatientService();

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;
    private List<Patient>     currentList;

    public AllPatientsPanel() {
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
        JLabel title = new JLabel("All Patients");
        title.setFont(AppFonts.HEADING_LG);
        title.setForeground(AppColors.TEXT_HEADING);
        JLabel sub = new JLabel("Registered patient accounts in the system");
        sub.setFont(AppFonts.SUBHEADING);
        sub.setForeground(AppColors.TEXT_MUTED);
        JPanel tp = new JPanel(); tp.setOpaque(false); tp.setLayout(new BoxLayout(tp, BoxLayout.Y_AXIS));
        tp.add(title); tp.add(sub);
        header.add(tp, BorderLayout.WEST);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        searchField = UIHelper.styledTextField(null);
        searchField.setPreferredSize(new Dimension(250, 36));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { applyFilter(); }
        });
        toolbar.add(UIHelper.formLabel("Search:"));
        toolbar.add(searchField);
        JButton refreshBtn = UIHelper.outlineButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(refreshBtn);

        // Table
        String[] cols = {"ID", "Name", "Age", "Gender", "Phone", "Email", "Blood Group", "Address", "Registered"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = UIHelper.styledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(50);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(180);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(7).setPreferredWidth(150);
        table.getColumnModel().getColumn(8).setPreferredWidth(120);

        JScrollPane scroll = UIHelper.scrollArea(table);

        JPanel topPanel = new JPanel(); topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(header); topPanel.add(toolbar);

        add(topPanel, BorderLayout.NORTH);
        add(scroll,   BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<List<Patient>, Void> worker = new SwingWorker<>() {
            @Override protected List<Patient> doInBackground() { return patientService.getAll(); }
            @Override protected void done() {
                try {
                    currentList = get();
                    renderTable(currentList);
                } catch (Exception ex) {
                    UIHelper.showError(AllPatientsPanel.this, "Failed to load patients: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void applyFilter() {
        if (currentList == null) return;
        String kw = searchField.getText().trim().toLowerCase();
        List<Patient> filtered = new java.util.ArrayList<>();
        for (Patient p : currentList) {
            if (kw.isEmpty() || p.getFullName().toLowerCase().contains(kw)
                || p.getEmail().toLowerCase().contains(kw)
                || p.getPhone().contains(kw)) {
                filtered.add(p);
            }
        }
        renderTable(filtered);
    }

    private void renderTable(List<Patient> list) {
        tableModel.setRowCount(0);
        for (Patient p : list) {
            tableModel.addRow(new Object[]{
                p.getId(), p.getFullName(), p.getAge(), p.getGender(),
                p.getPhone(), p.getEmail(),
                p.getBloodGroup() != null ? p.getBloodGroup() : "—",
                p.getAddress() != null ? p.getAddress() : "—",
                p.getCreatedAt() != null ? p.getCreatedAt().toString().substring(0, 10) : "—"
            });
        }
    }
}
