package view.pages;

import controller.admin.ManagePhonesController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.Phone;
import ui.Async;
import ui.Card;
import ui.Dialogs;
import ui.Fields;
import ui.Tables;
import ui.Theme;

/** Phone catalogue: searchable table plus add / edit / delete form. */
public class PhonesPage extends Page {

    private static final long serialVersionUID = 1L;

    private final ManagePhonesController controller = new ManagePhonesController();
    private final DefaultTableModel model = Tables.model(
            new Class<?>[] {Integer.class, String.class, Double.class, Integer.class}, "ID", "Name", "Price", "Stock");
    private final JTable table = new JTable(model);
    private final Fields.Text search = new Fields.Text("Search phones...");
    private final Fields.Text name = new Fields.Text("e.g. iPhone 15 Pro");
    private final Fields.Text price = new Fields.Text("0.00");
    private final Fields.Text stock = new Fields.Text("0");
    private final JLabel status = statusLabel();
    private final JButton add = Fields.primary("Add phone");
    private final JButton update = Fields.secondary("Save changes");
    private final JButton delete = Fields.danger("Delete");
    private final JButton clear = Fields.ghost("Clear");
    private int selectedId = -1;

    public PhonesPage() {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        Card tableCard = new Card(16);
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.add(search, BorderLayout.NORTH);
        tableCard.add(Tables.style(table), BorderLayout.CENTER);
        table.setRowSorter(sorter);
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void apply() {
                String q = search.getText().trim();
                sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q), 0, 1));
            }

            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { apply(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { apply(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { apply(); }
        });

        Card form = new Card(20);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(340, 0));
        JLabel heading = Fields.label("Phone details", 18f, java.awt.Font.BOLD, Theme.TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        heading.setAlignmentX(LEFT_ALIGNMENT);
        form.add(heading);
        form.add(Fields.labeled("NAME", name));
        form.add(Fields.labeled("PRICE", price));
        form.add(Fields.labeled("STOCK", stock));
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
        form.add(javax.swing.Box.createVerticalStrut(8));
        form.add(buttons);
        form.add(javax.swing.Box.createVerticalGlue());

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
        return "Phones";
    }

    @Override
    public String subtitle() {
        return "Manage the phone catalogue and stock levels";
    }

    @Override
    public void onShow() {
        reload();
    }

    private void reload() {
        Async.run(controller::getAllPhones, (List<Phone> phones) -> {
            model.setRowCount(0);
            for (Phone p : phones) {
                model.addRow(new Object[] {p.getId(), p.getName(), p.getPrice(), p.getStock()});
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
            name.setText(String.valueOf(model.getValueAt(m, 1)));
            price.setText(String.valueOf(model.getValueAt(m, 2)));
            stock.setText(String.valueOf(model.getValueAt(m, 3)));
        }
        refreshButtons();
    }

    private void refreshButtons() {
        boolean selected = selectedId >= 0;
        update.setEnabled(selected);
        delete.setEnabled(selected);
        add.setEnabled(!selected);
    }

    private void clearForm() {
        table.clearSelection();
        name.setText("");
        price.setText("");
        stock.setText("");
        say(status, " ", true);
        selectedId = -1;
        refreshButtons();
    }

    /** @return the parsed phone, or null after showing a validation message. */
    private Phone readForm() {
        String n = name.getText().trim();
        if (n.isEmpty()) {
            say(status, "Name is required.", false);
            return null;
        }
        try {
            double p = Double.parseDouble(price.getText().trim());
            int s = Integer.parseInt(stock.getText().trim());
            if (p < 0 || s < 0) {
                say(status, "Price and stock cannot be negative.", false);
                return null;
            }
            return new Phone(selectedId, n, p, s);
        } catch (NumberFormatException e) {
            say(status, "Price must be a number and stock a whole number.", false);
            return null;
        }
    }

    private void doAdd() {
        Phone p = readForm();
        if (p == null) {
            return;
        }
        Async.run(() -> controller.addPhone(p), ok -> {
            say(status, ok ? "Phone added." : "Could not add the phone.", ok);
            if (ok) {
                reload();
                name.setText("");
                price.setText("");
                stock.setText("");
            }
        });
    }

    private void doUpdate() {
        Phone p = readForm();
        if (p == null) {
            return;
        }
        Async.run(() -> controller.updatePhone(p), ok -> {
            say(status, ok ? "Changes saved." : "Could not save the changes.", ok);
            if (ok) {
                reload();
            }
        });
    }

    private void doDelete() {
        if (selectedId < 0 || !Dialogs.confirm(this, "Delete this phone? This cannot be undone.")) {
            return;
        }
        int id = selectedId;
        Async.run(() -> controller.deletePhone(id), ok -> {
            if (ok) {
                clearForm();
                reload();
                say(status, "Phone deleted.", true);
            } else {
                say(status, "Could not delete. It may be used on a bill.", false);
            }
        });
    }
}
