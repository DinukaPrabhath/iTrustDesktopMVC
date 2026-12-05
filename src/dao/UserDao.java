package dao;

import controller.db.DBConnection;
import exception.DataAccessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.User;
import util.PasswordHasher;

/** Data access for the {@code users} table. All SQL is parameterised. */
public class UserDao {

    private static final Logger LOG = Logger.getLogger(UserDao.class.getName());

    private static final String COLUMNS = "id, username, role";

    /**
     * Authenticates a user. Legacy plaintext passwords are transparently
     * upgraded to a salted hash on first successful login.
     */
    public Optional<User> authenticate(String username, String password, String role) {
        String sql = "SELECT id, username, role, password FROM users WHERE username = ? AND role = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, username);
            pst.setString(2, role);
            try (ResultSet rs = pst.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                String stored = rs.getString("password");
                User user = map(rs);
                if (PasswordHasher.verify(password, stored)) {
                    return Optional.of(user);
                }
                if (PasswordHasher.matchesLegacyPlaintext(password, stored)) {
                    upgradePassword(conn, user.getId(), password);
                    return Optional.of(user);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Authentication query failed", e);
        }
    }

    private void upgradePassword(Connection conn, int userId, String password) {
        try (PreparedStatement pst = conn.prepareStatement("UPDATE users SET password = ? WHERE id = ?")) {
            pst.setString(1, PasswordHasher.hash(password));
            pst.setInt(2, userId);
            pst.executeUpdate();
        } catch (SQLException e) {
            // Non-fatal: login still succeeds; column may be too short to hold a hash.
            LOG.log(Level.WARNING, "Could not upgrade legacy password hash for user " + userId, e);
        }
    }

    public boolean insert(User user, String rawPassword) {
        String sql = "INSERT INTO users (username, role, password) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, user.getUsername());
            pst.setString(2, user.getRole());
            pst.setString(3, PasswordHasher.hash(rawPassword));
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert user", e);
        }
    }

    public List<User> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM users";
        List<User> users = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                users.add(map(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to list users", e);
        }
    }

    public Optional<User> findById(int id) {
        String sql = "SELECT " + COLUMNS + " FROM users WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load user " + id, e);
        }
    }

    public boolean update(User user) {
        String sql = "UPDATE users SET username = ?, role = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, user.getUsername());
            pst.setString(2, user.getRole());
            pst.setInt(3, user.getId());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update user " + user.getId(), e);
        }
    }

    public boolean delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete user " + id, e);
        }
    }

    private static User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("role"));
    }
}
