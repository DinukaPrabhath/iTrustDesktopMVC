package view.pages;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;
import ui.Card;
import ui.Dialogs;
import ui.Fields;
import ui.Tables;
import ui.Theme;

/**
 * Generic list-and-form screen for modules whose database tables do not exist yet
 * (bookings, refunds, condition reports, repair updates). Entries live in memory only,
 * and the page says so.
 */
public class RecordsPage extends Page {

    private static final long serialVersionUID = 1L;

    private final String title;
    private final String subtitle;
    private final String[] columns;
    private final DefaultTableModel model;
    private final JTable table;
    private final JComponent[] inputs;
    private final JLabel status = statusLabel();
    private final JButton add = Fields.primary("Add");
    private final JButton update = Fields.secondary("Save changes");
    private final JButton delete = Fields.danger("Delete");
    private final JButton clear = Fields.ghost("Clear");
    private int nextId = 1;

    /**
     * @param columns   column names; column 0 is an auto-numbered ID
     * @param choices   per column: options for a drop-down, or null for free text; "@date" means today's date
     */
    private RecordsPage(String title, String subtitle, String[] columns, String[][] choices) {
        this.title = title;
        this.subtitle = subtitle;
        this.columns = columns;
        Class<?>[] types = new Class<?>[columns.length];
        java.util.Arrays.fill(types, String.class);
        types[0] = Integer.class;
        model = Tables.model(types, columns);
        table = new JTable(model);
        inputs = new JComponent[columns.length];

        Card tableCard = new Card(16);
        tableCard.setLayout(new BorderLayout(0, 12));
        JLabel banner = new JLabel("<html><b>Preview mode.</b> This module has no database table yet, "
                + "so entries are kept in memory and are lost when you close the app.</html>");
        banner.setOpaque(true);
        banner.setBackground(new Color(0xFEF3C7));
        banner.setForeground(new Color(0x92400E));
        banner.setFont(Theme.font(Font.PLAIN, 13f));
        banner.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        tableCard.add(banner, BorderLayout.NORTH);
        tableCard.add(Tables.style(table), BorderLayout.CENTER);

        Card form = new Card(20);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(340, 0));
        JLabel heading = Fields.label("Details", 18f, Font.BOLD, Theme.TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        heading.setAlignmentX(LEFT_ALIGNMENT);
        form.add(heading);
        for (int i = 1; i < columns.length; i++) {
            JComponent input;
            if (choices[i] != null && choices[i].length > 0 && !"@date".equals(choices[i][0])) {
                input = new Fields.Combo<>(choices[i]);
            } else {
                Fields.Text t = new Fields.Text("@date".equals(choices[i] == null ? "" : choices[i][0])
                        ? "yyyy-MM-dd" : "");
                if (choices[i] != null && "@date".equals(choices[i][0])) {
                    t.setText(LocalDate.now().toString());
                }
                input = t;
            }
            inputs[i] = input;
            form.add(Fields.labeled(columns[i].toUpperCase(), input));
        }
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

    public static RecordsPage bookings() {
        return new RecordsPage("Bookings", "Confirm customer bookings",
                new String[] {"ID", "Customer", "Product", "Quantity", "Status"},
                new String[][] {null, null, null, null, {"Pending", "Confirmed", "Cancelled"}});
    }

    public static RecordsPage refunds() {
        return new RecordsPage("Refunds", "Review and approve refund requests",
                new String[] {"ID", "Bill no", "Product", "Amount", "Status"},
                new String[][] {null, null, null, null, {"Pending", "Approved", "Rejected"}});
    }

    public static RecordsPage conditionReports() {
        return new RecordsPage("Condition Reports", "Record the condition of devices",
                new String[] {"ID", "Device", "Condition", "Date"},
                new String[][] {null, null, {"Excellent", "Good", "Fair", "Damaged"}, {"@date"}});
    }

    public static RecordsPage repairUpdates() {
        return new RecordsPage("Repair Updates", "Track repair progress",
                new String[] {"ID", "Device", "Description", "Date", "Status"},
                new String[][] {null, null, null, {"@date"}, {"In progress", "Waiting for parts", "Completed"}});
    }

    @Override
    public String title() {
        return title;
    }

    @Override
    public String subtitle() {
        return subtitle;
    }

    private String valueOf(int i) {
        JComponent c = inputs[i];
        if (c instanceof JTextComponent t) {
            return t.getText().trim();
        }
        return String.valueOf(((javax.swing.JComboBox<?>) c).getSelectedItem());
    }

    private void setValue(int i, String v) {
        JComponent c = inputs[i];
        if (c instanceof JTextComponent t) {
            t.setText(v);
        } else {
            ((javax.swing.JComboBox<?>) c).setSelectedItem(v);
        }
    }

    private Object[] readRow(Object id) {
        Object[] row = new Object[columns.length];
        row[0] = id;
        for (int i = 1; i < columns.length; i++) {
            row[i] = valueOf(i);
        }
        return row;
    }

    private boolean valid() {
        for (int i = 1; i < columns.length; i++) {
            if (inputs[i] instanceof JTextComponent && valueOf(i).isEmpty()) {
                say(status, columns[i] + " is required.", false);
                return false;
            }
        }
        return true;
    }

    private void fillFromSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int m = table.convertRowIndexToModel(row);
            for (int i = 1; i < columns.length; i++) {
                setValue(i, String.valueOf(model.getValueAt(m, i)));
            }
        }
        refreshButtons();
    }

    private void refreshButtons() {
        boolean selected = table.getSelectedRow() >= 0;
        add.setEnabled(!selected);
        update.setEnabled(selected);
        delete.setEnabled(selected);
    }

    private void clearForm() {
        table.clearSelection();
        for (int i = 1; i < columns.length; i++) {
            if (inputs[i] instanceof JTextComponent t) {
                t.setText(columns[i].equalsIgnoreCase("Date") ? LocalDate.now().toString() : "");
            }
        }
        say(status, " ", true);
        refreshButtons();
    }

    private void doAdd() {
        if (!valid()) {
            return;
        }
        model.addRow(readRow(nextId++));
        say(status, "Added.", true);
        clearForm();
    }

    private void doUpdate() {
        int row = table.getSelectedRow();
        if (row < 0 || !valid()) {
            return;
        }
        int m = table.convertRowIndexToModel(row);
        Object[] r = readRow(model.getValueAt(m, 0));
        for (int i = 1; i < r.length; i++) {
            model.setValueAt(r[i], m, i);
        }
        say(status, "Changes saved.", true);
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0 || !Dialogs.confirm(this, "Delete this entry?")) {
            return;
        }
        model.removeRow(table.convertRowIndexToModel(row));
        clearForm();
        say(status, "Deleted.", true);
    }
}
