package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Cursor;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import model.User;
import ui.Fields;
import ui.Theme;
import view.pages.BillingPage;
import view.pages.DashboardPage;
import view.pages.Page;
import view.pages.PhonesPage;
import view.pages.PricingPage;
import view.pages.RecordsPage;
import view.pages.UsersPage;

/** Application shell: dark sidebar navigation, page header, and the active page. */
public class MainWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    private final User user;
    private final String role;
    private final CardLayout cards = new CardLayout();
    private final JPanel pageHost = new JPanel(cards);
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, NavItem> navItems = new LinkedHashMap<>();
    private final JLabel titleLabel = new JLabel();
    private final JLabel subtitleLabel = new JLabel();
    private final Map<String, String> navLabels = new LinkedHashMap<>();
    private final Map<String, String> navHints = new LinkedHashMap<>();

    public MainWindow(User user, String role) {
        super("iTrust Mobile");
        this.user = user;
        this.role = role.toLowerCase(Locale.ROOT);
        Theme.install();
        buildPages();

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMain(), BorderLayout.CENTER);
        setContentPane(root);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1060, 680));
        setLocationRelativeTo(null);
        navigate("dashboard");
    }

    public User user() {
        return user;
    }

    public String role() {
        return role;
    }

    /** Keys and descriptions of every page except the dashboard, in menu order. */
    public Map<String, String> quickLinks() {
        Map<String, String> links = new LinkedHashMap<>();
        navLabels.forEach((k, v) -> {
            if (!k.equals("dashboard")) {
                links.put(k, v + "|" + navHints.get(k));
            }
        });
        return links;
    }

    private void register(String key, String label, String hint, Page page) {
        pages.put(key, page);
        navLabels.put(key, label);
        navHints.put(key, hint);
        pageHost.add(page, key);
    }

    private void buildPages() {
        register("dashboard", "Dashboard", "Overview", new DashboardPage(this));
        switch (role) {
            case "admin" -> {
                register("phones", "Phones", "Manage the phone catalogue and stock", new PhonesPage());
                register("users", "Users", "Create and manage staff accounts", new UsersPage(this));
            }
            case "manager" -> {
                register("pricing", "Pricing", "Review and assign phone prices", new PricingPage());
                register("refunds", "Refunds", "Review and approve refund requests",
                        RecordsPage.refunds());
            }
            case "shopassistant" -> {
                register("billing", "New Bill", "Create a customer bill and take payment", new BillingPage(this));
                register("bookings", "Bookings", "Confirm customer bookings", RecordsPage.bookings());
            }
            case "technician" -> {
                register("reports", "Condition Reports", "Record the condition of devices", RecordsPage.conditionReports());
                register("repairs", "Repair Updates", "Track repair progress", RecordsPage.repairUpdates());
            }
            default -> { }
        }
    }

    public void navigate(String key) {
        Page page = pages.get(key);
        if (page == null) {
            return;
        }
        cards.show(pageHost, key);
        titleLabel.setText(key.equals("dashboard") ? "Welcome back, " + user.getUsername() : page.title());
        subtitleLabel.setText(key.equals("dashboard") ? "Here is what is happening in the shop today" : page.subtitle());
        navItems.forEach((k, item) -> item.setActive(k.equals(key)));
        page.onShow();
    }

    private JComponent buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(Theme.SIDEBAR);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));
        side.setPreferredSize(new Dimension(250, 0));

        java.net.URL logoUrl = MainWindow.class.getResource("/view/logo.png");
        if (logoUrl != null) {
            Image scaled = new ImageIcon(logoUrl).getImage().getScaledInstance(190, -1, Image.SCALE_SMOOTH);
            JLabel logo = new JLabel(new ImageIcon(scaled));
            logo.setAlignmentX(LEFT_ALIGNMENT);
            logo.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
            side.add(logo);
        }
        side.add(Box.createVerticalStrut(28));

        JLabel menu = Fields.label("MENU", 11f, Font.BOLD, new Color(0x64748B));
        menu.setAlignmentX(LEFT_ALIGNMENT);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 0));
        side.add(menu);

        for (Map.Entry<String, String> e : navLabels.entrySet()) {
            NavItem item = new NavItem(e.getValue());
            item.addActionListener(ev -> navigate(e.getKey()));
            navItems.put(e.getKey(), item);
            item.setAlignmentX(LEFT_ALIGNMENT);
            side.add(item);
            side.add(Box.createVerticalStrut(4));
        }

        side.add(Box.createVerticalGlue());
        side.add(userChip());
        side.add(Box.createVerticalStrut(10));
        NavItem logout = new NavItem("Sign out");
        logout.addActionListener(e -> {
            dispose();
            new LoginView().setVisible(true);
        });
        logout.setAlignmentX(LEFT_ALIGNMENT);
        side.add(logout);
        return side;
    }

    private JComponent userChip() {
        JPanel chip = new JPanel(new BorderLayout(12, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.SIDEBAR_2);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        chip.setOpaque(false);
        chip.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        chip.setAlignmentX(LEFT_ALIGNMENT);
        chip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        String initial = user.getUsername().isEmpty() ? "?" : user.getUsername().substring(0, 1).toUpperCase(Locale.ROOT);
        JLabel avatar = new JLabel(initial, JLabel.CENTER) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.ACCENT);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(Theme.font(Font.BOLD, 16f));
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(40, 40));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Fields.label(user.getUsername(), 14f, Font.BOLD, Color.WHITE));
        text.add(Fields.label(prettyRole(), 12f, Font.PLAIN, new Color(0x94A3B8)));

        chip.add(avatar, BorderLayout.WEST);
        chip.add(text, BorderLayout.CENTER);
        return chip;
    }

    private String prettyRole() {
        return switch (role) {
            case "shopassistant" -> "Shop Assistant";
            case "admin" -> "Administrator";
            case "manager" -> "Manager";
            case "technician" -> "Technician";
            default -> role;
        };
    }

    private JComponent buildMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(28, 32, 18, 32));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titleLabel.setFont(Theme.font(Font.BOLD, 28f));
        titleLabel.setForeground(Theme.TEXT);
        subtitleLabel.setFont(Theme.font(Font.PLAIN, 14f));
        subtitleLabel.setForeground(Theme.MUTED);
        titles.add(titleLabel);
        titles.add(Box.createVerticalStrut(2));
        titles.add(subtitleLabel);
        JLabel date = Fields.label(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)),
                13f, Font.PLAIN, Theme.MUTED);
        header.add(titles, BorderLayout.WEST);
        header.add(date, BorderLayout.EAST);

        pageHost.setOpaque(false);
        pageHost.setBorder(BorderFactory.createEmptyBorder(0, 26, 26, 26));
        main.add(header, BorderLayout.NORTH);
        main.add(pageHost, BorderLayout.CENTER);
        return main;
    }

    /** Sidebar navigation button. */
    private static final class NavItem extends JButton {
        private static final long serialVersionUID = 1L;
        private boolean active;

        NavItem(String text) {
            super(text);
            setFont(Theme.font(Font.BOLD, 14f));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setRolloverEnabled(true);
        }

        void setActive(boolean a) {
            active = a;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            if (active) {
                g2.setColor(Theme.SIDEBAR_2);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.setFont(getFont());
            g2.setColor(active ? Color.WHITE : new Color(0xCBD5E1));
            java.awt.FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
