package ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** White rounded panel with a soft drop shadow. */
public class Card extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int SHADOW = 6;
    private static final int ARC = 18;

    public Card() {
        this(20);
    }

    public Card(int padding) {
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(padding + SHADOW, padding + SHADOW,
                padding + SHADOW + 2, padding + SHADOW));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth() - 2 * SHADOW;
        int h = getHeight() - 2 * SHADOW;
        for (int i = SHADOW; i > 0; i--) {
            g2.setColor(new Color(15, 23, 42, 4 + (SHADOW - i) * 2));
            g2.fillRoundRect(SHADOW - i, SHADOW - i + 2, w + 2 * i, h + 2 * i, ARC + i, ARC + i);
        }
        g2.setColor(Theme.CARD);
        g2.fillRoundRect(SHADOW, SHADOW, w, h, ARC, ARC);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(SHADOW, SHADOW, w - 1, h - 1, ARC, ARC);
        g2.dispose();
        super.paintComponent(g);
    }

    public Insets contentInsets() {
        return getInsets();
    }
}
