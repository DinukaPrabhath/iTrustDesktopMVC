package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** Modern text inputs, combo box, buttons and small layout helpers. */
public final class Fields {

    private Fields() { }

    static void paintField(Graphics g, JComponent c) {
        Graphics2D g2 = Theme.smooth(g);
        boolean focus = c.hasFocus() || (c instanceof JComboBox<?> cb && cb.isPopupVisible());
        g2.setColor(c.isEnabled() ? Color.WHITE : new Color(0xF8FAFC));
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 12, 12);
        g2.setColor(focus ? Theme.ACCENT : Theme.BORDER);
        g2.setStroke(new java.awt.BasicStroke(focus ? 2f : 1f));
        g2.drawRoundRect(focus ? 1 : 0, focus ? 1 : 0, c.getWidth() - (focus ? 3 : 1),
                c.getHeight() - (focus ? 3 : 1), 12, 12);
        g2.dispose();
    }

    private static void paintHint(Graphics g, JTextField f, String hint) {
        if (hint == null || f.getText().length() > 0 || f.hasFocus()) {
            return;
        }
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(new Color(0x94A3B8));
        g2.setFont(f.getFont());
        Insets in = f.getInsets();
        g2.drawString(hint, in.left, in.top + g2.getFontMetrics().getAscent()
                + (f.getHeight() - in.top - in.bottom - g2.getFontMetrics().getHeight()) / 2);
        g2.dispose();
    }

    /** Rounded single-line text input with optional placeholder. */
    public static class Text extends JTextField {
        private static final long serialVersionUID = 1L;
        private String hint;

        public Text() {
            this(null);
        }

        public Text(String hint) {
            this.hint = hint;
            setOpaque(false);
            setFont(Theme.font(Font.PLAIN, 14f));
            setForeground(Theme.TEXT);
            setCaretColor(Theme.ACCENT);
            setSelectionColor(Theme.ACCENT_SOFT);
            setSelectedTextColor(Theme.TEXT);
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        }

        public void setHint(String hint) {
            this.hint = hint;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            paintField(g, this);
            super.paintComponent(g);
            paintHint(g, this, hint);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, 42);
        }
    }

    /** Rounded password input. */
    public static class Password extends JPasswordField {
        private static final long serialVersionUID = 1L;

        public Password() {
            setOpaque(false);
            setFont(Theme.font(Font.PLAIN, 14f));
            setForeground(Theme.TEXT);
            setCaretColor(Theme.ACCENT);
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            paintField(g, this);
            super.paintComponent(g);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, 42);
        }
    }

    /** Rounded combo box with a chevron and a clean popup list. */
    public static class Combo<E> extends JComboBox<E> {
        private static final long serialVersionUID = 1L;

        @SafeVarargs
        public Combo(E... items) {
            super(items);
            init();
        }

        public Combo() {
            init();
        }

        private void init() {
            setOpaque(false);
            setFont(Theme.font(Font.PLAIN, 14f));
            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
            setUI(new BasicComboBoxUI() {
                @Override
                protected JButton createArrowButton() {
                    JButton b = new JButton() {
                        private static final long serialVersionUID = 1L;

                        @Override
                        public void paint(Graphics g) {
                            // invisible: the chevron is drawn by the combo itself
                        }
                    };
                    b.setPreferredSize(new Dimension(0, 0));
                    return b;
                }

                @Override
                protected void installDefaults() {
                    super.installDefaults();
                    squareButton = false;
                }

                @Override
                public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                    // painted by the component
                }

                @Override
                protected ComboPopup createPopup() {
                    BasicComboPopup p = new BasicComboPopup(comboBox);
                    p.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
                    return p;
                }
            });
            setRenderer(new DefaultListCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean selected, boolean focus) {
                    JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                    l.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                    l.setOpaque(index >= 0);
                    l.setBackground(selected ? Theme.ACCENT_SOFT : Color.WHITE);
                    l.setForeground(Theme.TEXT);
                    return l;
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            paintField(g, this);
            super.paintComponent(g);
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.MUTED);
            g2.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            int cx = getWidth() - 20;
            int cy = getHeight() / 2;
            g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
            g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, 42);
        }
    }

    /** A small caption above an input. */
    public static JPanel labeled(String caption, JComponent input) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = new JLabel(caption);
        l.setFont(Theme.font(Font.BOLD, 12f));
        l.setForeground(Theme.MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(l);
        p.add(input);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        return p;
    }

    private static JButton button(String text, String variant) {
        JButton b = new JButton(text);
        b.putClientProperty("variant", variant);
        b.setFont(Theme.font(Font.BOLD, 14f));
        b.setForeground(Color.WHITE);
        b.setUI(new RoundedButtonUI());
        return b;
    }

    public static JButton primary(String text)   { return button(text, "primary"); }
    public static JButton secondary(String text) { return button(text, "secondary"); }
    public static JButton danger(String text)    { return button(text, "danger"); }
    public static JButton ghost(String text)     { return button(text, "ghost"); }

    public static JLabel label(String text, float size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        return l;
    }
}
