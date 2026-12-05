package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.UIManager;

/** Design tokens (colours, fonts) and global Swing defaults for the modern light theme. */
public final class Theme {

    public static final Color SIDEBAR   = new Color(0x0F172A);
    public static final Color SIDEBAR_2 = new Color(0x1E293B);
    public static final Color BG        = new Color(0xF1F5F9);
    public static final Color CARD      = Color.WHITE;
    public static final Color TEXT      = new Color(0x0F172A);
    public static final Color MUTED     = new Color(0x64748B);
    public static final Color BORDER    = new Color(0xE2E8F0);
    public static final Color ACCENT    = new Color(0x6366F1);
    public static final Color ACCENT_SOFT = new Color(0xE0E7FF);
    public static final Color DANGER    = new Color(0xEF4444);
    public static final Color SUCCESS   = new Color(0x16A34A);
    public static final Color WARNING   = new Color(0xF59E0B);

    private static final String FAMILY = "Segoe UI";
    private static boolean installed;

    private Theme() { }

    public static Font font(int style, float size) {
        return new Font(FAMILY, style, 1).deriveFont(style, size);
    }

    public static Graphics2D smooth(java.awt.Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /** Linear blend of two colours; {@code ratio} is the share of {@code b}. */
    public static Color mix(Color a, Color b, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        return new Color(
                Math.round(a.getRed() * (1 - r) + b.getRed() * r),
                Math.round(a.getGreen() * (1 - r) + b.getGreen() * r),
                Math.round(a.getBlue() * (1 - r) + b.getBlue() * r));
    }

    /** Sets global defaults once (fonts, dialogs, button and scrollbar UIs). */
    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // keep default look and feel
        }
        Font base = font(Font.PLAIN, 14f);
        for (String k : new String[] {"Label.font", "Button.font", "TextField.font", "PasswordField.font",
            "ComboBox.font", "Table.font", "OptionPane.messageFont", "OptionPane.buttonFont",
            "List.font", "ToolTip.font", "TextArea.font"}) {
            UIManager.put(k, base);
        }
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("ToolTip.background", SIDEBAR);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("Button.background", ACCENT);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("ButtonUI", RoundedButtonUI.class.getName());
        UIManager.put(RoundedButtonUI.class.getName(), RoundedButtonUI.class);
        UIManager.put("ScrollBarUI", ModernScrollBarUI.class.getName());
        UIManager.put(ModernScrollBarUI.class.getName(), ModernScrollBarUI.class);
    }
}
