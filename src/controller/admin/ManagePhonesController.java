package controller.admin;

import dao.PhoneDao;
import exception.DataAccessException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Phone;

/** CRUD operations for the phone catalogue, used by the admin screens. */
public class ManagePhonesController {

    private static final Logger LOG = Logger.getLogger(ManagePhonesController.class.getName());

    private final PhoneDao phoneDao;

    public ManagePhonesController() {
        this(new PhoneDao());
    }

    public ManagePhonesController(PhoneDao phoneDao) {
        this.phoneDao = phoneDao;
    }

    public boolean addPhone(Phone phone) {
        if (!isValid(phone)) {
            return false;
        }
        try {
            return phoneDao.insert(phone);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "addPhone failed", e);
            return false;
        }
    }

    public List<Phone> getAllPhones() {
        try {
            return phoneDao.findAll();
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "getAllPhones failed", e);
            return Collections.emptyList();
        }
    }

    public boolean updatePhone(Phone phone) {
        if (!isValid(phone)) {
            return false;
        }
        try {
            return phoneDao.update(phone);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "updatePhone failed", e);
            return false;
        }
    }

    public boolean deletePhone(int id) {
        try {
            return phoneDao.delete(id);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "deletePhone failed", e);
            return false;
        }
    }

    public Phone getPhoneById(int id) {
        try {
            return phoneDao.findById(id).orElse(null);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "getPhoneById failed", e);
            return null;
        }
    }

    private static boolean isValid(Phone p) {
        return p != null && p.getName() != null && !p.getName().isBlank()
                && p.getPrice() >= 0 && p.getStock() >= 0;
    }
}
