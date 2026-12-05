package dao;

import controller.db.DBConnection;
import exception.DataAccessException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** Persists a bill and its line items atomically in one transaction. */
public class BillDao {

    /** One line of a bill. */
    public record Item(int phoneId, int quantity, double unitPrice, double subtotal) { }

    /**
     * @return true if the bill and all of its items were committed
     */
    public boolean save(String customerName, Date billDate, double total, int cashierId, List<Item> items) {
        String billSql = "INSERT INTO bills (customer_name, bill_date, total_amount, cashier_id) VALUES (?, ?, ?, ?)";
        String itemSql = "INSERT INTO bill_items (bill_id, P_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement billPst = con.prepareStatement(billSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement itemPst = con.prepareStatement(itemSql)) {

                billPst.setString(1, customerName);
                billPst.setDate(2, billDate);
                billPst.setDouble(3, total);
                billPst.setInt(4, cashierId);
                billPst.executeUpdate();

                int billId;
                try (ResultSet keys = billPst.getGeneratedKeys()) {
                    if (!keys.next()) {
                        con.rollback();
                        return false;
                    }
                    billId = keys.getInt(1);
                }

                for (Item item : items) {
                    itemPst.setInt(1, billId);
                    itemPst.setInt(2, item.phoneId());
                    itemPst.setInt(3, item.quantity());
                    itemPst.setDouble(4, item.unitPrice());
                    itemPst.setDouble(5, item.subtotal());
                    itemPst.addBatch();
                }
                itemPst.executeBatch();
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to save bill", e);
        }
    }
}
