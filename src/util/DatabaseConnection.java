package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class for managing JDBC MySQL database connections.
 */
public class DatabaseConnection {
    private static final String URL =
            "jdbc:mysql://localhost:3306/db_parkir_otomatis?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver tidak ditemukan di classpath/lib.", e);
        }
    }

    private DatabaseConnection() {
    }

    /**
     * Opens and returns a new JDBC Connection to db_parkir_otomatis.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
