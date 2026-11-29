package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reusable JDBC connection class.
 * Every DAO method calls DBConnection.getConnection() inside a
 * try-with-resources block, so the connection is closed right after use.
 */
public class DBConnection {

    // ====== CHANGE THESE THREE VALUES TO MATCH YOUR MYSQL ======
    private static final String DB_NAME  = "DBMS_miniproject";
    private static final String USER     = "root";           // your MySQL username
    private static final String PASSWORD = "shrau@3003";  // your MySQL password
    // ===========================================================

    private static final String URL =
            "jdbc:mysql://localhost:3306/" + DB_NAME
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";

    // Utility class: no objects needed.
    private DBConnection() { }

    /** Opens a NEW connection. The caller must close it (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Opens and immediately closes a connection. Throws SQLException if it fails. */
    public static void testConnection() throws SQLException {
        try (Connection con = getConnection()) {
            if (!con.isValid(3)) {
                throw new SQLException("Connection opened but is not valid.");
            }
        }
    }
}
