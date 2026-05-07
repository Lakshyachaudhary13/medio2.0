package database;

import exception.DatabaseException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton JDBC connection manager for MySQL.
 *
 * Why PreparedStatement? — Prevents SQL injection, improves performance
 * through query caching, and handles type conversion automatically.
 *
 * Why JDBC? — Standard Java API for relational databases; works with any
 * JDBC-compliant driver without framework overhead.
 */
public class DatabaseConnection {
    // ── Connection parameters — adjust to your MySQL setup ────
    private static final String HOST     = "localhost";
    private static final int    PORT     = 3306;
    private static final String DATABASE = "hospital_management_system";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";          // Change as needed

    private static final String URL =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
        + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static Connection connection;

    private DatabaseConnection() {}

    /**
     * Returns the singleton connection, creating it if necessary.
     * Demonstrates lazy initialization and Singleton pattern.
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                connection.setAutoCommit(true);
            }
        } catch (ClassNotFoundException e) {
            throw new DatabaseException(
                "MySQL JDBC Driver not found. Add mysql-connector-j to /lib folder.", e);
        } catch (SQLException e) {
            throw new DatabaseException(
                "Cannot connect to MySQL at " + HOST + ":" + PORT +
                ". Ensure MySQL is running and credentials are correct.\nError: " + e.getMessage(), e);
        }
        return connection;
    }

    /** Close connection gracefully — call on application exit. */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }

    /** Test connectivity — used during startup. */
    public static boolean testConnection() {
        try {
            Connection c = getConnection();
            return c != null && !c.isClosed();
        } catch (DatabaseException e) {
            return false;
        } catch (java.sql.SQLException e) {
            return false;
        }
    }
}
