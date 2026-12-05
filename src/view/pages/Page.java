package view.pages;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;
import ui.Theme;

/** A screen shown inside the main window. */
public abstract class Page extends JPanel {

    private static final long serialVersionUID = 1L;

    protected Page() {
        super(new BorderLayout(0, 16));
        setOpaque(false);
    }

    public abstract String title();

    public abstract String subtitle();

    /** Called every time the page becomes visible; reload data here. */
    public void onShow() { }

    /** A coloured one-line message used for success/error feedback. */
    protected static JLabel statusLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(Theme.font(Font.BOLD, 13f));
        return l;
    }

    protected static void say(JLabel label, String message, boolean ok) {
        label.setForeground(ok ? Theme.SUCCESS : Theme.DANGER);
        label.setText(message);
    }
}
