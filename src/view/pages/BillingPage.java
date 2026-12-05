package view.pages;

import controller.admin.ManagePhonesController;
import controller.shopassistant.BillController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Phone;
import ui.Async;
import ui.Card;
import ui.Fields;
import ui.Tables;
import ui.Theme;
import view.MainWindow;

/** Point-of-sale: build a bill from catalogue phones and save it in one transaction. */
public class BillingPage extends Page {

    private static final long serialVersionUID = 1L;

    /** Combo entry that shows a phone nicely. */
    private record Option(Phone phone) {
        @Override
        public String toString() {
            return phone.getName() + "   -   " + String.format("%,.2f", phone.getPrice());
        }
    }

    private final MainWindow window;
    private final BillController billController = new BillController();
    private final ManagePhonesController phones = new ManagePhonesController();
    private final DefaultTableModel model = Tables.model(
            new Class<?>[] {Integer.class, String.class, Integer.class, Double.class, Double.class},
            "ID", "Product", "Qty", "Unit price", "Subtotal");
    private final JTable table = new JTable(model);
    private final Fields.Text customer = new Fields.Text("Customer name");
    private final Fields.Text date = new Fields.Text("yyyy-MM-dd");
    private final Fields.Combo<Option> product = new Fields.Combo<>();
    private final Fields.Text qty = new Fields.Text("1");
    private final JLabel total = Fields.label("0.00", 30f, java.awt.Font.BOLD, Theme.TEXT);
    private final JLabel status = statusLabel();
    private final JButton create = Fields.primary("Create bill");

    public BillingPage(MainWindow window) {
        this.window = window;

        Card form = new Card(20);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(350, 0));
        JLabel h1 = Fields.label("Bill details", 18f, java.awt.Font.BOLD, Theme.TEXT);
        h1.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        h1.setAlignmentX(LEFT_ALIGNMENT);
        form.add(h1);
        form.add(Fields.labeled("CUSTOMER", customer));
        form.add(Fields.labeled("DATE", date));
        form.add(Box.createVerticalStrut(6));
        JLabel h2 = Fields.label("Add an item", 16f, java.awt.Font.BOLD, Theme.TEXT);
        h2.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        h2.setAlignmentX(LEFT_ALIGNMENT);
        form.add(h2);
        form.add(Fields.labeled("PRODUCT", product));
        form.add(Fields.labeled("QUANTITY", qty));
        JButton addItem = Fields.secondary("Add to bill");
        addItem.setAlignmentX(LEFT_ALIGNMENT);
        addItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        addItem.addActionListener(e -> addItem());
        form.add(addItem);
        form.add(Box.createVerticalGlue());

        Card items = new Card(16);
        items.setLayout(new BorderLayout(0, 14));
        items.add(Tables.style(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JPanel totalBox = new JPanel();
        totalBox.setOpaque(false);
        totalBox.setLayout(new BoxLayout(totalBox, BoxLayout.Y_AXIS));
        totalBox.add(Fields.label("TOTAL", 12f, java.awt.Font.BOLD, Theme.MUTED));
        totalBox.add(total);
        totalBox.add(status);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton remove = Fields.secondary("Remove selected");
        JButton clearAll = Fields.ghost("Clear");
        actions.add(clearAll);
        actions.add(remove);
        actions.add(create);
        footer.add(totalBox, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        items.add(footer, BorderLayout.SOUTH);

        add(items, BorderLayout.CENTER);
        add(form, BorderLayout.WEST);

        remove.addActionListener(e -> removeSelected());
        clearAll.addActionListener(e -> {
            model.setRowCount(0);
            recalc();
        });
        create.addActionListener(e -> createBill());
    }

    @Override
    public String title() {
        return "New Bill";
    }

    @Override
    public String subtitle() {
        return "Create a customer bill and take payment";
    }

    @Override
    public void onShow() {
        if (date.getText().isBlank()) {
            date.setText(LocalDate.now().toString());
        }
        Async.run(phones::getAllPhones, (List<Phone> list) -> {
            product.removeAllItems();
            for (Phone p : list) {
                product.addItem(new Option(p));
            }
        });
    }

    private void addItem() {
        Option o = (Option) product.getSelectedItem();
        if (o == null) {
            say(status, "Choose a product first.", false);
            return;
        }
        int q;
        try {
            q = Integer.parseInt(qty.getText().trim());
        } catch (NumberFormatException e) {
            say(status, "Quantity must be a whole number.", false);
            return;
        }
        if (q <= 0) {
            say(status, "Quantity must be at least 1.", false);
            return;
        }
        Phone p = o.phone();
        model.addRow(new Object[] {p.getId(), p.getName(), q, p.getPrice(), q * p.getPrice()});
        qty.setText("1");
        say(status, " ", true);
        recalc();
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            say(status, "Select an item to remove.", false);
            return;
        }
        model.removeRow(table.convertRowIndexToModel(row));
        recalc();
    }

    private double recalc() {
        double sum = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            sum += ((Number) model.getValueAt(i, 4)).doubleValue();
        }
        total.setText(String.format("%,.2f", sum));
        return sum;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void createBill() {
        String name = customer.getText().trim();
        String day = date.getText().trim();
        double sum = recalc();
        if (name.isEmpty()) {
            say(status, "Enter the customer name.", false);
            return;
        }
        if (model.getRowCount() == 0) {
            say(status, "Add at least one item.", false);
            return;
        }
        Vector<Vector> rows = new Vector<>(model.getDataVector());
        create.setEnabled(false);
        Async.run(() -> billController.saveBill(name, day, sum, window.user().getId(), rows), ok -> {
            create.setEnabled(true);
            if (ok) {
                say(status, "Bill saved.", true);
                customer.setText("");
                model.setRowCount(0);
                recalc();
            } else {
                say(status, "Could not save the bill. Check the date (yyyy-MM-dd).", false);
            }
        });
    }
}
