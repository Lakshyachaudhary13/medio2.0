package ui;

import model.Patient;
import model.Prescription;
import service.PrescriptionService;
import util.AppColors;
import util.AppFonts;
import util.SessionManager;
import util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Patient view of their prescriptions with detail popup.
 */
public class PatientPrescriptionPanel extends JPanel {
    private final PrescriptionService rxService = new PrescriptionService();
    private final Patient patient = SessionManager.getInstance().getPatient();

    private JTable            table;
    private DefaultTableModel tableModel;
    private List<Prescription> currentList;

    public PatientPrescriptionPanel() {
        setBackground(AppColors.LIGHT_GRAY);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        JLabel title = new JLabel("My Prescriptions");
        title.setFont(AppFonts.HEADING_LG);
        title.setForeground(AppColors.TEXT_HEADING);
        JLabel sub = new JLabel("View prescriptions from your completed appointments");
        sub.setFont(AppFonts.SUBHEADING);
        sub.setForeground(AppColors.TEXT_MUTED);
        JPanel tp = new JPanel(); tp.setOpaque(false); tp.setLayout(new BoxLayout(tp, BoxLayout.Y_AXIS));
        tp.add(title); tp.add(sub);
        JButton refreshBtn = UIHelper.outlineButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        header.add(tp, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);

        String[] cols = {"ID", "Doctor", "Visit Date", "Medicines (preview)", "Next Visit", "View"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 5; }
        };
        table = UIHelper.styledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(280);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);

        table.getColumn("View").setCellRenderer((t, v, sel, foc, r, c) -> UIHelper.outlineButton("Details"));
        table.getColumn("View").setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            int row;
            JButton btn = UIHelper.outlineButton("Details");
            { btn.addActionListener(e -> { fireEditingStopped(); showDetails(row); }); }
            public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) { row = r; return btn; }
            public Object getCellEditorValue() { return "view"; }
        });

        JScrollPane scroll = UIHelper.scrollArea(table);
        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<List<Prescription>, Void> sw = new SwingWorker<>() {
            @Override protected List<Prescription> doInBackground() {
                return rxService.getByPatientId(patient.getId());
            }
            @Override protected void done() {
                try {
                    currentList = get();
                    renderTable(currentList);
                } catch (Exception ex) {
                    UIHelper.showError(PatientPrescriptionPanel.this, ex.getMessage());
                }
            }
        };
        sw.execute();
    }

    private void renderTable(List<Prescription> list) {
        tableModel.setRowCount(0);
        for (Prescription p : list) {
            String medPreview = p.getMedicines();
            if (medPreview != null && medPreview.length() > 60) medPreview = medPreview.substring(0, 57) + "...";
            tableModel.addRow(new Object[]{
                p.getPrescriptionId(),
                p.getDoctorName(),
                p.getAppointmentDateStr(),
                medPreview,
                p.getNextVisitDate() != null ? p.getNextVisitDate().toString() : "—",
                "view"
            });
        }
    }

    private void showDetails(int row) {
        if (currentList == null || row >= currentList.size()) return;
        Prescription rx = currentList.get(row);

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Prescription Details", true);
        dlg.setSize(500, 420);
        UIHelper.centerOnScreen(dlg);

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel title = new JLabel("Prescription #" + rx.getPrescriptionId());
        title.setFont(AppFonts.HEADING_MD);
        title.setForeground(AppColors.PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel[] fields = {
            info("Doctor:",         rx.getDoctorName()),
            info("Visit Date:",     rx.getAppointmentDateStr()),
            info("Next Visit:",     rx.getNextVisitDate() != null ? rx.getNextVisitDate().toString() : "Not specified")
        };

        JLabel medTitle = new JLabel("Medicines / Dosage");
        medTitle.setFont(AppFonts.LABEL);
        medTitle.setForeground(AppColors.TEXT_BODY);
        medTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextArea medArea = UIHelper.styledTextArea(4, 30);
        medArea.setText(rx.getMedicines());
        medArea.setEditable(false);
        medArea.setBackground(AppColors.LIGHT_GRAY);
        JScrollPane medScroll = UIHelper.scrollArea(medArea);
        medScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        medScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel notesTitle = new JLabel("Doctor Notes");
        notesTitle.setFont(AppFonts.LABEL);
        notesTitle.setForeground(AppColors.TEXT_BODY);
        notesTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextArea notesArea = UIHelper.styledTextArea(3, 30);
        notesArea.setText(rx.getNotes() != null ? rx.getNotes() : "No additional notes.");
        notesArea.setEditable(false);
        notesArea.setBackground(AppColors.LIGHT_GRAY);
        JScrollPane notesScroll = UIHelper.scrollArea(notesArea);
        notesScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        notesScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton closeBtn = UIHelper.primaryButton("Close");
        closeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        closeBtn.addActionListener(e -> dlg.dispose());

        panel.add(title);
        panel.add(Box.createVerticalStrut(16));
        for (JLabel f : fields) { f.setAlignmentX(Component.LEFT_ALIGNMENT); panel.add(f); panel.add(Box.createVerticalStrut(6)); }
        panel.add(Box.createVerticalStrut(8));
        panel.add(medTitle);
        panel.add(Box.createVerticalStrut(4));
        panel.add(medScroll);
        panel.add(Box.createVerticalStrut(12));
        panel.add(notesTitle);
        panel.add(Box.createVerticalStrut(4));
        panel.add(notesScroll);
        panel.add(Box.createVerticalStrut(16));
        panel.add(closeBtn);

        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    private JLabel info(String label, String value) {
        JLabel lbl = new JLabel("<html><b>" + label + "</b>  " + value + "</html>");
        lbl.setFont(AppFonts.BODY);
        lbl.setForeground(AppColors.TEXT_BODY);
        return lbl;
    }
}
