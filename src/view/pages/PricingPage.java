package view.pages;

import controller.admin.ManagePhonesController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Phone;
import ui.Async;
import ui.Card;
import ui.Fields;
import ui.Tables;
import ui.Theme;

/** Managers review current prices and assign a new price to a phone. */
public class PricingPage extends Page {

    private static final long serialVersionUID = 1L;

    private final ManagePhonesController controller = new ManagePhonesController();
    private final DefaultTableModel model = Tables.model(
            new Class<?>[] {Integer.class, String.class, Double.class, Integer.class}, "ID", "Name", "Price", "Stock");
    private final JTable table = new JTable(model);
    private final JLabel selected = Fields.label("Select a phone from the table", 15f, java.awt.Font.BOLD, Theme.MUTED);
    private final Fields.Text newPrice = new Fields.Text("New price");
    private final JLabel status = statusLabel();
    private final JButton assign = Fields.primary("Assign price");
    private Phone current;

    public PricingPage() {
        Card tableCard = new Card(16);
        tableCard.setLayout(new BorderLayout());
        tableCard.add(Tables.style(table), BorderLayout.CENTER);

        Card form = new Card(20);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(340, 0));
        JLabel heading = Fields.label("Assign price", 18f, java.awt.Font.BOLD, Theme.TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        heading.setAlignmentX(LEFT_ALIGNMENT);
        selected.setAlignmentX(LEFT_ALIGNMENT);
        selected.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        status.setAlignmentX(LEFT_ALIGNMENT);
        assign.setAlignmentX(LEFT_ALIGNMENT);
        assign.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        assign.setEnabled(false);
        form.add(heading);
        form.add(selected);
        form.add(Fields.labeled("NEW PRICE", newPrice));
        form.add(status);
        form.add(Box.createVerticalStrut(8));
        form.add(assign);
        form.add(Box.createVerticalGlue());

        add(tableCard, BorderLayout.CENTER);
        add(form, BorderLayout.EAST);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = table.getSelectedRow();
            if (row < 0) {
                current = null;
                selected.setText("Select a phone from the table");
                selected.setForeground(Theme.MUTED);
            } else {
                int m = table.convertRowIndexToModel(row);
                current = new Phone((Integer) model.getValueAt(m, 0), String.valueOf(model.getValueAt(m, 1)),
                        (Double) model.getValueAt(m, 2), (Integer) model.getValueAt(m, 3));
                selected.setText(current.getName() + "  -  now " + String.format("%,.2f", current.getPrice()));
                selected.setForeground(Theme.TEXT);
                newPrice.setText(String.valueOf(current.getPrice()));
            }
            assign.setEnabled(current != null);
        });
        assign.addActionListener(e -> doAssign());
    }

    @Override
    public String title() {
        return "Pricing";
    }

    @Override
    public String subtitle() {
        return "Review and assign phone prices";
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

    private void doAssign() {
        if (current == null) {
            return;
        }
        double price;
        try {
            price = Double.parseDouble(newPrice.getText().trim());
        } catch (NumberFormatException e) {
            say(status, "Enter a valid price.", false);
            return;
        }
        if (price < 0) {
            say(status, "Price cannot be negative.", false);
            return;
        }
        Phone updated = new Phone(current.getId(), current.getName(), price, current.getStock());
        Async.run(() -> controller.updatePhone(updated), ok -> {
            say(status, ok ? "Price updated." : "Could not update the price.", ok);
            if (ok) {
                reload();
            }
        });
    }
}
