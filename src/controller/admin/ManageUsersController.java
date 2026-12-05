package controller.admin;

import dao.UserDao;
import exception.DataAccessException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.User;

/** CRUD operations for users, used by the admin screens. */
public class ManageUsersController {

    private static final Logger LOG = Logger.getLogger(ManageUsersController.class.getName());
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserDao userDao;

    public ManageUsersController() {
        this(new UserDao());
    }

    public ManageUsersController(UserDao userDao) {
        this.userDao = userDao;
    }

    /** Adds a user; the password is stored only as a salted hash. */
    public boolean addUser(User user, String password) {
        if (user == null || isBlank(user.getUsername()) || isBlank(user.getRole())
                || password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return false;
        }
        try {
            return userDao.insert(user, password);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "addUser failed", e);
            return false;
        }
    }

    public List<User> getAllUsers() {
        try {
            return userDao.findAll();
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "getAllUsers failed", e);
            return Collections.emptyList();
        }
    }

    public boolean updateUser(User user) {
        try {
            return userDao.update(user);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "updateUser failed", e);
            return false;
        }
    }

    public boolean deleteUser(int id) {
        try {
            return userDao.delete(id);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "deleteUser failed", e);
            return false;
        }
    }

    public User getUserById(int id) {
        try {
            return userDao.findById(id).orElse(null);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "getUserById failed", e);
            return null;
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
