package codecanon;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

/** Shared look and feel: colours, fonts and small component factories. */
public final class Theme {
    private Theme() {}

    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color ACCENT = new Color(0x0EA5E9);
    public static final Color BG = new Color(0xF1F5F9);
    public static final Color GOOGLE = new Color(0xDB4437);
    public static final Color TEXT = new Color(0x1E293B);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color SUCCESS = new Color(0x059669);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color DANGER = new Color(0xDC2626);

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);

    /** Rounded, hover-aware button. */
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = !isEnabled() ? Color.LIGHT_GRAY
                        : getModel().isPressed() ? bg.darker()
                        : getModel().isRollover() ? bg.brighter() : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(BOLD);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return b;
    }

    /** White rounded card with a soft shadow. */
    public static JPanel card(LayoutManager lm) {
        JPanel p = new JPanel(lm) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42, 25));
                g2.fillRoundRect(0, 4, getWidth() - 1, getHeight() - 5, 22, 22);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 5, 22, 22);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        return p;
    }

    /** Full-screen gradient background. */
    public static JPanel background(LayoutManager lm) {
        JPanel p = new JPanel(lm) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x312E81), getWidth(), getHeight(), new Color(0x0E7490)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    /** Gradient top bar. The subtitle label can be changed later with setSubtitle(). */
    public static JPanel header(String title, String subtitle, JComponent right) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, PRIMARY, getWidth(), 0, ACCENT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));

        JLabel t = new JLabel(title);
        t.setFont(TITLE.deriveFont(22f));
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel(subtitle);
        s.setFont(BODY);
        s.setForeground(new Color(0xE0E7FF));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(t);
        left.add(s);
        p.add(left, BorderLayout.CENTER);
        if (right != null) p.add(right, BorderLayout.EAST);
        p.putClientProperty("subtitle", s);
        return p;
    }

    public static void setSubtitle(JComponent header, String text) {
        ((JLabel) header.getClientProperty("subtitle")).setText(text);
    }

    public static <T extends JComponent> T style(T c) {
        c.setFont(BODY);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCBD5E1), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        return c;
    }

    public static JTextField field() {
        return style(new JTextField(20));
    }

    /** Vertical form: pairs of (String label, JComponent input). */
    public static JPanel form(Object... pairs) {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 10));
        p.setOpaque(false);
        for (int i = 0; i < pairs.length; i += 2) {
            JLabel l = new JLabel((String) pairs[i]);
            l.setFont(BOLD);
            l.setForeground(MUTED);
            JPanel row = new JPanel(new BorderLayout(0, 4));
            row.setOpaque(false);
            row.add(l, BorderLayout.NORTH);
            row.add((Component) pairs[i + 1], BorderLayout.CENTER);
            p.add(row);
        }
        return p;
    }

    public static JPanel statCard(String title, JLabel value, Color accent) {
        JPanel p = card(new GridLayout(2, 1, 0, 4));
        value.setFont(new Font("Segoe UI", Font.BOLD, 28));
        value.setForeground(accent);
        JLabel t = new JLabel(title);
        t.setFont(BOLD);
        t.setForeground(MUTED);
        p.add(value);
        p.add(t);
        return p;
    }

    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public static void styleTable(JTable t) {
        t.setFont(BODY);
        t.setRowHeight(30);
        t.setGridColor(new Color(0xE2E8F0));
        t.setShowVerticalLines(false);
        t.setSelectionBackground(new Color(0xE0E7FF));
        t.setSelectionForeground(TEXT);
        JTableHeader h = t.getTableHeader();
        h.setFont(BOLD);
        h.setBackground(PRIMARY);
        h.setForeground(Color.WHITE);
        h.setReorderingAllowed(false);
    }

    /** Colours a status column: paid = green, rejected = red, awaiting = amber. */
    public static TableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String s = String.valueOf(v);
                if (!sel) {
                    l.setForeground(s.equals(Models.Registration.PAID) ? SUCCESS
                            : s.equals(Models.Registration.REJECTED) ? DANGER
                            : s.equals(Models.Registration.SUBMITTED) ? WARNING : MUTED);
                }
                l.setFont(BOLD);
                return l;
            }
        };
    }

    public static boolean confirm(Component parent, Component form, String title) {
        return JOptionPane.showConfirmDialog(parent, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Code Canon", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Code Canon", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Escapes text before putting it into an HTML label. */
    public static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
