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
import model.Phone;

/** Data access for the {@code phones} table. */
public class PhoneDao {

    public boolean insert(Phone phone) {
        String sql = "INSERT INTO phones (P_name, P_price, Stock) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, phone.getName());
            pst.setDouble(2, phone.getPrice());
            pst.setInt(3, phone.getStock());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert phone", e);
        }
    }

    public List<Phone> findAll() {
        List<Phone> phones = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT P_id, P_name, P_price, Stock FROM phones");
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                phones.add(map(rs));
            }
            return phones;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to list phones", e);
        }
    }

    public Optional<Phone> findById(int id) {
        String sql = "SELECT P_id, P_name, P_price, Stock FROM phones WHERE P_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load phone " + id, e);
        }
    }

    public boolean update(Phone phone) {
        String sql = "UPDATE phones SET P_name = ?, P_price = ?, Stock = ? WHERE P_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, phone.getName());
            pst.setDouble(2, phone.getPrice());
            pst.setInt(3, phone.getStock());
            pst.setInt(4, phone.getId());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update phone " + phone.getId(), e);
        }
    }

    public boolean delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("DELETE FROM phones WHERE P_id = ?")) {
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete phone " + id, e);
        }
    }

    private static Phone map(ResultSet rs) throws SQLException {
        return new Phone(rs.getInt("P_id"), rs.getString("P_name"), rs.getDouble("P_price"), rs.getInt("Stock"));
    }
}
