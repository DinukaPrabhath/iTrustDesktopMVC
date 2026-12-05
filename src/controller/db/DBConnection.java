package controller.db;

import config.AppConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Opens JDBC connections using externalised configuration. Callers must close the connection. */
public final class DBConnection {

    private static final Logger LOG = Logger.getLogger(DBConnection.class.getName());

    private DBConnection() { }

    /**
     * @return a new open connection
     * @throws SQLException if the database is unreachable or credentials are wrong
     */
    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(AppConfig.dbUrl(), AppConfig.dbUser(), AppConfig.dbPassword());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database connection failed: " + e.getMessage());
            throw e;
        }
    }
}
