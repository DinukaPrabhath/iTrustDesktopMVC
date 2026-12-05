package controller.shopassistant;

import dao.BillDao;
import dao.PhoneDao;
import exception.DataAccessException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Phone;

/** Looks up products and saves bills for the shop assistant screens. */
public class BillController {

    private static final Logger LOG = Logger.getLogger(BillController.class.getName());

    private final PhoneDao phoneDao;
    private final BillDao billDao;

    public BillController() {
        this(new PhoneDao(), new BillDao());
    }

    public BillController(PhoneDao phoneDao, BillDao billDao) {
        this.phoneDao = phoneDao;
        this.billDao = billDao;
    }

    /** @return the phone, or {@code null} if it does not exist or the lookup failed. */
    public Phone getProductDetails(int phoneId) {
        try {
            return phoneDao.findById(phoneId).orElse(null);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "getProductDetails failed", e);
            return null;
        }
    }

    /**
     * Saves a bill and its items in one transaction.
     *
     * @param billDate        ISO date {@code yyyy-MM-dd}
     * @param billItemsData   rows of {@code [P_id, name, quantity, unitPrice, subtotal]}
     */
    @SuppressWarnings("rawtypes")
    public boolean saveBill(String customerName, String billDate, double totalAmount,
                            int cashierId, java.util.Vector<java.util.Vector> billItemsData) {
        Date sqlDate;
        try {
            sqlDate = Date.valueOf(billDate);
        } catch (IllegalArgumentException e) {
            LOG.warning("Invalid bill date '" + billDate + "'; expected yyyy-MM-dd");
            return false;
        }

        List<BillDao.Item> items;
        try {
            items = toItems(billItemsData);
        } catch (ClassCastException | IndexOutOfBoundsException | NullPointerException e) {
            LOG.log(Level.WARNING, "Malformed bill item rows", e);
            return false;
        }
        if (items.isEmpty() || totalAmount <= 0) {
            return false;
        }

        try {
            return billDao.save(customerName, sqlDate, totalAmount, cashierId, items);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "saveBill failed", e);
            return false;
        }
    }

    @SuppressWarnings("rawtypes")
    private static List<BillDao.Item> toItems(java.util.Vector<java.util.Vector> rows) {
        List<BillDao.Item> items = new ArrayList<>(rows.size());
        for (java.util.Vector row : rows) {
            items.add(new BillDao.Item(
                    ((Number) row.get(0)).intValue(),
                    ((Number) row.get(2)).intValue(),
                    ((Number) row.get(3)).doubleValue(),
                    ((Number) row.get(4)).doubleValue()));
        }
        return items;
    }
}
