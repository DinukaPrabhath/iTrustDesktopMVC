package view.pages;

import controller.admin.ManagePhonesController;
import controller.admin.ManageUsersController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Phone;
import ui.Async;
import ui.Card;
import ui.Fields;
import ui.Theme;
import view.MainWindow;

/** Landing page: live shop statistics and shortcuts to the user's pages. */
public class DashboardPage extends Page {

    private static final long serialVersionUID = 1L;

    private final MainWindow window;
    private final JLabel phones = value();
    private final JLabel units = value();
    private final JLabel worth = value();
    private final JLabel low = value();
    private final JLabel users = value();
    private final JPanel tiles = new JPanel(new GridLayout(1, 3, 16, 0));
    private boolean tilesBuilt;

    public DashboardPage(MainWindow window) {
        this.window = window;
        boolean admin = "admin".equals(window.role());

        JPanel stats = new JPanel(new GridLayout(1, admin ? 5 : 4, 16, 0));
        stats.setOpaque(false);
        stats.add(stat("Phones", phones, Theme.ACCENT));
        stats.add(stat("Units in stock", units, new Color(0x0EA5E9)));
        stats.add(stat("Inventory value", worth, Theme.SUCCESS));
        stats.add(stat("Low stock", low, Theme.WARNING));
        if (admin) {
            stats.add(stat("Staff accounts", users, new Color(0xEC4899)));
        }

        tiles.setOpaque(false);

        JLabel section = Fields.label("Quick actions", 18f, Font.BOLD, Theme.TEXT);
        section.setBorder(BorderFactory.createEmptyBorder(8, 2, 12, 0));
        JPanel lower = new JPanel(new BorderLayout());
        lower.setOpaque(false);
        lower.add(section, BorderLayout.NORTH);
        lower.add(tiles, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout(0, 18));
        wrap.setOpaque(false);
        wrap.add(stats, BorderLayout.NORTH);
        wrap.add(lower, BorderLayout.CENTER);
        add(wrap, BorderLayout.NORTH);
    }

    @Override
    public String title() {
        return "Dashboard";
    }

    @Override
    public String subtitle() {
        return "Overview";
    }

    @Override
    public void onShow() {
        buildTiles();
        boolean admin = "admin".equals(window.role());
        Async.run(() -> {
            List<Phone> all = new ManagePhonesController().getAllPhones();
            int userCount = admin ? new ManageUsersController().getAllUsers().size() : 0;
            return new Object[] {all, userCount};
        }, r -> {
            @SuppressWarnings("unchecked")
            List<Phone> all = (List<Phone>) r[0];
            int totalUnits = 0;
            double total = 0;
            int lowCount = 0;
            for (Phone p : all) {
                totalUnits += p.getStock();
                total += p.getStock() * p.getPrice();
                if (p.getStock() <= 2) {
                    lowCount++;
                }
            }
            phones.setText(String.valueOf(all.size()));
            units.setText(String.format("%,d", totalUnits));
            worth.setText(String.format("%,.0f", total));
            low.setText(String.valueOf(lowCount));
            users.setText(String.valueOf(r[1]));
        });
    }

    /** Built on first show because all pages are registered after this one is constructed. */
    private void buildTiles() {
        if (tilesBuilt) {
            return;
        }
        tilesBuilt = true;
        for (Map.Entry<String, String> e : window.quickLinks().entrySet()) {
            String[] parts = e.getValue().split("[|]", 2);
            tiles.add(tile(e.getKey(), parts[0], parts.length > 1 ? parts[1] : ""));
        }
        for (int i = window.quickLinks().size(); i < 3; i++) {
            JPanel filler = new JPanel();
            filler.setOpaque(false);
            tiles.add(filler);
        }
        tiles.revalidate();
        tiles.repaint();
    }

    private static JLabel value() {
        JLabel l = new JLabel("-");
        l.setFont(Theme.font(Font.BOLD, 30f));
        l.setForeground(Theme.TEXT);
        return l;
    }

    private static Card stat(String caption, JLabel value, Color accent) {
        Card c = new Card(18);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        JLabel cap = Fields.label(caption, 13f, Font.PLAIN, Theme.MUTED);
        JPanel bar = new JPanel();
        bar.setBackground(accent);
        bar.setMaximumSize(new java.awt.Dimension(36, 4));
        bar.setPreferredSize(new java.awt.Dimension(36, 4));
        bar.setAlignmentX(LEFT_ALIGNMENT);
        cap.setAlignmentX(LEFT_ALIGNMENT);
        value.setAlignmentX(LEFT_ALIGNMENT);
        c.add(bar);
        c.add(Box.createVerticalStrut(12));
        c.add(cap);
        c.add(Box.createVerticalStrut(4));
        c.add(value);
        return c;
    }

    private Card tile(String key, String title, String description) {
        Card c = new Card(22);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel t = Fields.label(title, 18f, Font.BOLD, Theme.TEXT);
        JLabel d = Fields.label("<html>" + description + "</html>", 13f, Font.PLAIN, Theme.MUTED);
        JLabel open = Fields.label("Open  →", 13f, Font.BOLD, Theme.ACCENT);
        t.setAlignmentX(LEFT_ALIGNMENT);
        d.setAlignmentX(LEFT_ALIGNMENT);
        open.setAlignmentX(LEFT_ALIGNMENT);
        c.add(t);
        c.add(Box.createVerticalStrut(6));
        c.add(d);
        c.add(Box.createVerticalStrut(18));
        c.add(open);
        c.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                window.navigate(key);
            }
        });
        return c;
    }
}
