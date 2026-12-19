package com.studentrecords.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens JDBC connections to MySQL.
 *
 * Settings come from environment variables so no password is committed to Git:
 * DB_URL, DB_USER, DB_PASSWORD. The defaults suit a local MySQL install.
 */
public final class Database {

    private static final String URL = env("DB_URL",
            "jdbc:mysql://localhost:3306/student_records"
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = env("DB_USER", "root");
    private static final String PASSWORD = env("DB_PASSWORD", "");

    // Load the MySQL driver explicitly. When the app is started with "mvn exec:java",
    // DriverManager does not discover the driver automatically ("No suitable driver").
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "MySQL JDBC driver not found on the classpath: " + e.getMessage());
        }
    }

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return (value == null || value.isEmpty()) ? fallback : value;
    }
}