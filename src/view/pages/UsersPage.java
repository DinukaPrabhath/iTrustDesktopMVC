package view.pages;

import controller.admin.ManageUsersController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.User;
import ui.Async;
import ui.Card;
import ui.Dialogs;
import ui.Fields;
import ui.Tables;
import ui.Theme;
import view.MainWindow;

/** Staff accounts: list, create, change role/name, delete. Passwords are hashed on creation. */
public class UsersPage extends Page {

    private static final long serialVersionUID = 1L;

    private final MainWindow window;
    private final ManageUsersController controller = new ManageUsersController();
    private final DefaultTableModel model = Tables.model(
            new Class<?>[] {Integer.class, String.class, String.class}, "ID", "Username", "Role");
    private final JTable table = new JTable(model);
    private final Fields.Text username = new Fields.Text("e.g. sarah");
    private final Fields.Combo<String> role =
            new Fields.Combo<>("admin", "manager", "shopassistant", "technician");
    private final Fields.Password password = new Fields.Password();
    private final JPanel passwordRow = Fields.labeled("PASSWORD (8+ characters, new users only)", password);
    private final JLabel status = statusLabel();
    private final JButton add = Fields.primary("Add user");
    private final JButton update = Fields.secondary("Save changes");
    private final JButton delete = Fields.danger("Delete");
    private final JButton clear = Fields.ghost("Clear");
    private int selectedId = -1;

    public UsersPage(MainWindow window) {
        this.window = window;
        Card tableCard = new Card(16);
        tableCard.setLayout(new BorderLayout());
        tableCard.add(Tables.style(table), BorderLayout.CENTER);

        Card form = new Card(20);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(340, 0));
        JLabel heading = Fields.label("User details", 18f, java.awt.Font.BOLD, Theme.TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        heading.setAlignmentX(LEFT_ALIGNMENT);
        form.add(heading);
        form.add(Fields.labeled("USERNAME", username));
        form.add(Fields.labeled("ROLE", role));
        form.add(passwordRow);
        status.setAlignmentX(LEFT_ALIGNMENT);
        form.add(status);
        JPanel buttons = new JPanel(new GridLayout(2, 2, 10, 10));
        buttons.setOpaque(false);
        buttons.setAlignmentX(LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);
        form.add(Box.createVerticalStrut(8));
        form.add(buttons);
        form.add(Box.createVerticalGlue());

        add(tableCard, BorderLayout.CENTER);
        add(form, BorderLayout.EAST);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFromSelection();
            }
        });
        add.addActionListener(e -> doAdd());
        update.addActionListener(e -> doUpdate());
        delete.addActionListener(e -> doDelete());
        clear.addActionListener(e -> clearForm());
        refreshButtons();
    }

    @Override
    public String title() {
        return "Users";
    }

    @Override
    public String subtitle() {
        return "Create and manage staff accounts";
    }

    @Override
    public void onShow() {
        reload();
    }

    private void reload() {
        Async.run(controller::getAllUsers, (List<User> users) -> {
            model.setRowCount(0);
            for (User u : users) {
                model.addRow(new Object[] {u.getId(), u.getUsername(), u.getRole()});
            }
        });
    }

    private void fillFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            selectedId = -1;
        } else {
            int m = table.convertRowIndexToModel(row);
            selectedId = (Integer) model.getValueAt(m, 0);
            username.setText(String.valueOf(model.getValueAt(m, 1)));
            role.setSelectedItem(String.valueOf(model.getValueAt(m, 2)).toLowerCase());
            password.setText("");
        }
        refreshButtons();
    }

    private void refreshButtons() {
        boolean selected = selectedId >= 0;
        update.setEnabled(selected);
        delete.setEnabled(selected && selectedId != window.user().getId());
        add.setEnabled(!selected);
        password.setEnabled(!selected);
        passwordRow.setVisible(!selected);
    }

    private void clearForm() {
        table.clearSelection();
        username.setText("");
        password.setText("");
        role.setSelectedIndex(0);
        say(status, " ", true);
        selectedId = -1;
        refreshButtons();
    }

    private void doAdd() {
        String name = username.getText().trim();
        String pass = new String(password.getPassword());
        if (name.isEmpty()) {
            say(status, "Username is required.", false);
            return;
        }
        if (pass.length() < 8) {
            say(status, "Password must be at least 8 characters.", false);
            return;
        }
        User u = new User(name, String.valueOf(role.getSelectedItem()));
        Async.run(() -> controller.addUser(u, pass), ok -> {
            say(status, ok ? "User added." : "Could not add the user (name may already exist).", ok);
            if (ok) {
                username.setText("");
                password.setText("");
                reload();
            }
        });
    }

    private void doUpdate() {
        String name = username.getText().trim();
        if (name.isEmpty()) {
            say(status, "Username is required.", false);
            return;
        }
        User u = new User(selectedId, name, String.valueOf(role.getSelectedItem()));
        Async.run(() -> controller.updateUser(u), ok -> {
            say(status, ok ? "Changes saved." : "Could not save the changes.", ok);
            if (ok) {
                reload();
            }
        });
    }

    private void doDelete() {
        if (selectedId < 0 || !Dialogs.confirm(this, "Delete this user account?")) {
            return;
        }
        int id = selectedId;
        Async.run(() -> controller.deleteUser(id), ok -> {
            if (ok) {
                clearForm();
                reload();
                say(status, "User deleted.", true);
            } else {
                say(status, "Could not delete the user.", false);
            }
        });
    }
}
