package controller;

import dao.UserDao;
import exception.DataAccessException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.User;

/** Handles user authentication for the login screen. */
public class LoginController {

    private static final Logger LOG = Logger.getLogger(LoginController.class.getName());

    private final UserDao userDao;

    public LoginController() {
        this(new UserDao());
    }

    public LoginController(UserDao userDao) {
        this.userDao = userDao;
    }

    /** @return true only if the credentials match a user with the given role. */
    public boolean authenticate(String username, String password, String role) {
        return login(username, password, role).isPresent();
    }

    public Optional<User> login(String username, String password, String role) {
        if (isBlank(username) || isBlank(password) || isBlank(role)) {
            return Optional.empty();
        }
        try {
            return userDao.authenticate(username.trim(), password, role);
        } catch (DataAccessException e) {
            LOG.log(Level.SEVERE, "Login failed due to a data access error", e);
            return Optional.empty();
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
