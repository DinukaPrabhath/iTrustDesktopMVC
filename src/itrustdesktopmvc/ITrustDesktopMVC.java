package itrustdesktopmvc;

import javax.swing.SwingUtilities;
import ui.Theme;
import view.LoginView;

/** Application entry point. */
public final class ITrustDesktopMVC {

    private ITrustDesktopMVC() { }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        // Swing components must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new LoginView().setVisible(true);
        });
    }
}
