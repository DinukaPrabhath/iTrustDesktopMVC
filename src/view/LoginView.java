package view;

import controller.LoginController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import ui.Async;
import ui.Fields;
import ui.Theme;

/** Split-screen sign-in: brand panel on the left, form on the right. */
public class LoginView extends JFrame {

    private static final long serialVersionUID = 1L;

    private final LoginController controller = new LoginController();
    private final Fields.Text username = new Fields.Text("Enter your username");
    private final Fields.Password password = new Fields.Password();
    private final Fields.Combo<String> role =
            new Fields.Combo<>("admin", "manager", "shopassistant", "technician");
    private final JButton signIn = Fields.primary("Sign in");
    private final JLabel error = new JLabel(" ");

    public LoginView() {
        super("iTrust Mobile - Sign in");
        Theme.install();
        JPanel root = new JPanel(new java.awt.GridLayout(1, 2));
        root.add(brandPanel());
        root.add(formPanel());
        setContentPane(root);
        getRootPane().setDefaultButton(signIn);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1020, 640);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel brandPanel() {
        JPanel p = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR, getWidth(), getHeight(), new Color(0x3730A3)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillOval(getWidth() - 220, -120, 360, 360);
                g2.fillOval(-140, getHeight() - 200, 340, 340);
                g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(0, 52, 0, 52));
        p.add(Box.createVerticalGlue());

        java.net.URL url = LoginView.class.getResource("/view/logo.png");
        if (url != null) {
            Image img = new ImageIcon(url).getImage().getScaledInstance(340, -1, Image.SCALE_SMOOTH);
            JLabel logo = new JLabel(new ImageIcon(img));
            logo.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(logo);
        }
        p.add(Box.createVerticalStrut(28));
        JLabel headline = Fields.label("<html>Run your mobile shop<br>with confidence.</html>", 30f, Font.BOLD, Color.WHITE);
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(headline);
        p.add(Box.createVerticalStrut(14));
        for (String line : new String[] {"Inventory and pricing in one place", "Fast billing at the counter",
            "Role-based access for every team member"}) {
            JLabel l = Fields.label("•  " + line, 14f, Font.PLAIN, new Color(0xC7D2FE));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            l.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            p.add(l);
        }
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel formPanel() {
        JPanel outer = new JPanel(new java.awt.GridBagLayout());
        outer.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(360, 440));

        JLabel hello = Fields.label("Welcome back", 28f, Font.BOLD, Theme.TEXT);
        JLabel sub = Fields.label("Sign in to continue to your workspace", 14f, Font.PLAIN, Theme.MUTED);
        hello.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(BorderFactory.createEmptyBorder(4, 0, 28, 0));
        form.add(hello);
        form.add(sub);
        form.add(Fields.labeled("USERNAME", username));
        form.add(Fields.labeled("PASSWORD", password));
        form.add(Fields.labeled("ROLE", role));

        error.setFont(Theme.font(Font.BOLD, 13f));
        error.setForeground(Theme.DANGER);
        error.setAlignmentX(Component.LEFT_ALIGNMENT);
        error.setBorder(BorderFactory.createEmptyBorder(0, 2, 10, 0));
        form.add(error);

        signIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        signIn.addActionListener(e -> attemptLogin());
        form.add(signIn);

        outer.add(form);
        return outer;
    }

    private void attemptLogin() {
        String user = username.getText().trim();
        String pass = new String(password.getPassword());
        String selectedRole = String.valueOf(role.getSelectedItem());
        if (user.isEmpty() || pass.isEmpty()) {
            error.setText("Enter your username and password.");
            return;
        }
        error.setText(" ");
        signIn.setEnabled(false);
        signIn.setText("Signing in...");
        Async.run(() -> controller.login(user, pass, selectedRole), result -> {
            signIn.setEnabled(true);
            signIn.setText("Sign in");
            if (result.isPresent()) {
                new MainWindow(result.get(), selectedRole).setVisible(true);
                dispose();
            } else {
                error.setText("Invalid username, password or role.");
                password.setText("");
                password.requestFocusInWindow();
            }
        });
    }
}
