package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Flat rounded button. Variant is read from the client property {@code "variant"}:
 * {@code primary} (default), {@code secondary}, {@code danger}, {@code ghost}.
 */
public class RoundedButtonUI extends BasicButtonUI {

    public static ComponentUI createUI(JComponent c) {
        return new RoundedButtonUI();
    }

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        AbstractButton b = (AbstractButton) c;
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
    }

    private static String variant(JComponent c) {
        Object v = c.getClientProperty("variant");
        return v == null ? "primary" : v.toString();
    }

    private static Color fillFor(String v) {
        return switch (v) {
            case "secondary" -> Color.WHITE;
            case "danger" -> Theme.DANGER;
            case "ghost" -> new Color(0, 0, 0, 0);
            default -> Theme.ACCENT;
        };
    }

    static Color textFor(String v) {
        return switch (v) {
            case "secondary" -> Theme.TEXT;
            case "ghost" -> Theme.MUTED;
            default -> Color.WHITE;
        };
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        ButtonModel m = b.getModel();
        String v = variant(c);
        Color base = fillFor(v);
        Color fill = base;
        boolean light = v.equals("secondary") || v.equals("ghost");
        if (!b.isEnabled()) {
            fill = light ? new Color(0xF8FAFC) : Theme.mix(base, Color.WHITE, 0.55f);
        } else if (m.isPressed()) {
            fill = light ? new Color(0xE2E8F0) : Theme.mix(base, Color.BLACK, 0.18f);
        } else if (m.isRollover()) {
            fill = light ? new Color(0xF1F5F9) : Theme.mix(base, Color.BLACK, 0.08f);
        }
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 12, 12);
        if (v.equals("secondary")) {
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 12, 12);
        }
        g2.dispose();
        b.setForeground(textFor(v));
        super.paint(g, c);
    }

    @Override
    protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
        AbstractButton b = (AbstractButton) c;
        FontMetrics fm = g.getFontMetrics();
        Graphics2D g2 = Theme.smooth(g);
        g2.setFont(b.getFont());
        g2.setColor(b.isEnabled() ? textFor(variant(c)) : Theme.MUTED);
        g2.drawString(text, textRect.x, textRect.y + fm.getAscent());
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        Dimension d = super.getPreferredSize(c);
        return new Dimension(d.width, Math.max(d.height, 40));
    }
}
