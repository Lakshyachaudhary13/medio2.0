package util;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Reusable UI factory methods for MediSlot Swing components.
 */
public final class UIHelper {
    private UIHelper() {}

    // ── Buttons ────────────────────────────────────────────────
    public static JButton primaryButton(String text) {
        return styledButton(text, AppColors.PRIMARY, Color.WHITE, AppColors.PRIMARY_DARK);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, AppColors.RED, Color.WHITE, new Color(0xB91C1C));
    }

    public static JButton successButton(String text) {
        return styledButton(text, AppColors.GREEN, Color.WHITE, new Color(0x15803D));
    }

    public static JButton tealButton(String text) {
        return styledButton(text, AppColors.TEAL, Color.WHITE, AppColors.TEAL_DARK);
    }

    public static JButton outlineButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(AppColors.LIGHT_GRAY);
                } else if (getModel().isRollover()) {
                    g2.setColor(AppColors.BLUE_LIGHT);
                } else {
                    g2.setColor(Color.WHITE);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(AppColors.PRIMARY);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(AppFonts.BUTTON);
        btn.setForeground(AppColors.PRIMARY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 24, 38));
        return btn;
    }

    private static JButton styledButton(String text, Color bg, Color fg, Color hover) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? hover :
                            getModel().isRollover() ? hover : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(AppFonts.BUTTON);
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 24, 38));
        return btn;
    }

    // ── Text Fields ─────────────────────────────────────────────
    public static JTextField styledTextField(String placeholder) {
        JTextField tf = new JTextField(20);
        tf.setFont(AppFonts.BODY);
        tf.setForeground(AppColors.TEXT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(AppColors.BORDER_GRAY, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        tf.setBackground(Color.WHITE);
        if (placeholder != null && !placeholder.isEmpty()) {
            setPlaceholder(tf, placeholder);
        }
        return tf;
    }

    public static JPasswordField styledPasswordField(String placeholder) {
        JPasswordField pf = new JPasswordField(20);
        pf.setFont(AppFonts.BODY);
        pf.setForeground(AppColors.TEXT_BODY);
        pf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(AppColors.BORDER_GRAY, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        pf.setBackground(Color.WHITE);
        return pf;
    }

    public static JTextArea styledTextArea(int rows, int cols) {
        JTextArea ta = new JTextArea(rows, cols);
        ta.setFont(AppFonts.BODY);
        ta.setForeground(AppColors.TEXT_BODY);
        ta.setBackground(Color.WHITE);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return ta;
    }

    public static JScrollPane scrollArea(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(new LineBorder(AppColors.BORDER_GRAY, 1));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    public static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(AppFonts.BODY);
        cb.setBackground(Color.WHITE);
        cb.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(AppColors.BORDER_GRAY, 1, true),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return cb;
    }

    // ── Labels ──────────────────────────────────────────────────
    public static JLabel heading(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppFonts.HEADING_LG);
        lbl.setForeground(AppColors.TEXT_HEADING);
        return lbl;
    }

    public static JLabel subheading(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppFonts.SUBHEADING);
        lbl.setForeground(AppColors.TEXT_MUTED);
        return lbl;
    }

    public static JLabel formLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppFonts.LABEL);
        lbl.setForeground(AppColors.TEXT_BODY);
        return lbl;
    }

    public static JLabel statusBadge(String status) {
        JLabel badge = new JLabel(" " + status + " ", SwingConstants.CENTER);
        badge.setFont(AppFonts.SMALL_BOLD);
        badge.setForeground(AppColors.statusColor(status));
        badge.setBackground(AppColors.statusBackground(status));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return badge;
    }

    // ── Panels ──────────────────────────────────────────────────
    public static JPanel card(String title) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(AppColors.BORDER_GRAY, 1, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        if (title != null && !title.isEmpty()) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(AppFonts.HEADING_SM);
            titleLabel.setForeground(AppColors.TEXT_HEADING);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
            card.add(titleLabel, BorderLayout.NORTH);
        }
        return card;
    }

    public static JPanel pageHeader(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBackground(AppColors.LIGHT_GRAY);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        JLabel t = new JLabel(title);
        t.setFont(AppFonts.HEADING_LG);
        t.setForeground(AppColors.TEXT_HEADING);
        panel.add(t, BorderLayout.NORTH);
        if (subtitle != null) {
            JLabel s = new JLabel(subtitle);
            s.setFont(AppFonts.SUBHEADING);
            s.setForeground(AppColors.TEXT_MUTED);
            panel.add(s, BorderLayout.CENTER);
        }
        return panel;
    }

    public static JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(AppColors.BORDER_GRAY);
        return sep;
    }

    // ── Table ───────────────────────────────────────────────────
    public static JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(AppFonts.TABLE_CELL);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(AppColors.BLUE_LIGHT);
        table.setSelectionForeground(AppColors.TEXT_HEADING);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setForeground(AppColors.TEXT_BODY);

        JTableHeader header = table.getTableHeader();
        header.setFont(AppFonts.TABLE_HEADER);
        header.setBackground(AppColors.LIGHT_GRAY);
        header.setForeground(AppColors.TEXT_HEADING);
        header.setBorder(new MatteBorder(0, 0, 2, 0, AppColors.BORDER_GRAY));
        header.setReorderingAllowed(false);

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean selected, boolean focused, int row, int col) {
                super.getTableCellRendererComponent(t, val, selected, focused, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
                    setForeground(AppColors.TEXT_BODY);
                }
                return this;
            }
        });
        return table;
    }

    // ── Dialogs ─────────────────────────────────────────────────
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error",
            JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success",
            JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ── Utilities ────────────────────────────────────────────────
    private static void setPlaceholder(JTextField tf, String placeholder) {
        tf.setForeground(AppColors.TEXT_MUTED);
        tf.setText(placeholder);
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (tf.getText().equals(placeholder)) {
                    tf.setText("");
                    tf.setForeground(AppColors.TEXT_BODY);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) {
                    tf.setForeground(AppColors.TEXT_MUTED);
                    tf.setText(placeholder);
                }
            }
        });
    }

    public static void setUIDefaults() {
        UIManager.put("OptionPane.messageFont",   AppFonts.BODY);
        UIManager.put("OptionPane.buttonFont",    AppFonts.BUTTON);
        UIManager.put("Button.font",              AppFonts.BUTTON);
        UIManager.put("Label.font",               AppFonts.BODY);
        UIManager.put("TextField.font",           AppFonts.BODY);
        UIManager.put("ComboBox.font",            AppFonts.BODY);
        UIManager.put("Table.font",               AppFonts.TABLE_CELL);
        UIManager.put("TableHeader.font",         AppFonts.TABLE_HEADER);
        UIManager.put("ScrollBar.width",          8);
    }

    /** Center a window on screen. */
    public static void centerOnScreen(Window w) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        w.setLocation(
            (screen.width  - w.getWidth())  / 2,
            (screen.height - w.getHeight()) / 2
        );
    }

    /** Wrap a label+field pair in a vertical panel. */
    public static JPanel labeledField(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(formLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }
}
