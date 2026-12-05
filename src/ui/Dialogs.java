package ui;

import java.awt.Component;
import javax.swing.JOptionPane;

/** Thin wrappers so every dialog has consistent titles. */
public final class Dialogs {

    private Dialogs() { }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "iTrust Mobile", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Something went wrong", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
