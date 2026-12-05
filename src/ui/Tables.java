package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/** Builds consistently styled tables. */
public final class Tables {

    private Tables() { }

    /** Read-only model with typed columns so sorting works numerically. */
    public static DefaultTableModel model(Class<?>[] types, String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return types != null && c < types.length ? types[c] : Object.class;
            }
        };
    }

    /** Applies the theme and wraps the table in a borderless scroll pane. */
    public static JScrollPane style(JTable t) {
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(44);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        t.setForeground(Theme.TEXT);
        t.setSelectionBackground(Theme.ACCENT_SOFT);
        t.setSelectionForeground(Theme.TEXT);
        t.setFont(Theme.font(Font.PLAIN, 14f));
        t.setAutoCreateRowSorter(true);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, v, sel, false, row, col);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF1F5F9)),
                        BorderFactory.createEmptyBorder(0, 16, 0, 16)));
                l.setBackground(sel ? Theme.ACCENT_SOFT : Color.WHITE);
                l.setForeground(Theme.TEXT);
                l.setHorizontalAlignment(v instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
                if (v instanceof Double d) {
                    l.setText(String.format("%,.2f", d));
                }
                return l;
            }
        };
        t.setDefaultRenderer(Object.class, cell);
        t.setDefaultRenderer(Integer.class, cell);
        t.setDefaultRenderer(Double.class, cell);
        t.setDefaultRenderer(String.class, cell);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 42));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, v == null ? "" : v.toString().toUpperCase(),
                        false, false, row, col);
                l.setOpaque(true);
                l.setBackground(new Color(0xF8FAFC));
                l.setForeground(Theme.MUTED);
                l.setFont(Theme.font(Font.BOLD, 11.5f));
                Class<?> cls = tbl.getColumnClass(col);
                l.setHorizontalAlignment(Number.class.isAssignableFrom(cls) ? SwingConstants.RIGHT : SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                        BorderFactory.createEmptyBorder(0, 16, 0, 16)));
                return l;
            }
        });

        JScrollPane sp = new JScrollPane(t) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }
}
