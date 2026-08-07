package com.smartemail.database;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import com.smartemail.utility.AppLogger;

public class DatabaseConnection {

    private static String dbType = "H2"; // Default fallback
    private static String url;
    private static String username;
    private static String password;
    private static String driver;

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("application.properties")) {
            Properties prop = new Properties();
            if (input != null) {
                prop.load(input);
                dbType = prop.getProperty("db.type", "H2").toUpperCase();
                if ("MYSQL".equals(dbType)) {
                    url = prop.getProperty("db.mysql.url", "jdbc:mysql://localhost:3306/smart_email_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
                    username = prop.getProperty("db.mysql.user", "root");
                    password = prop.getProperty("db.mysql.password", "");
                    driver = "com.mysql.cj.jdbc.Driver";
                }
            }
        } catch (Exception e) {
            AppLogger.warn("Could not load application.properties, falling back to embedded H2: " + e.getMessage());
        }

        if (!"MYSQL".equals(dbType)) {
            dbType = "H2";
            url = "jdbc:h2:./smart_email_db;MODE=MySQL;AUTO_SERVER=TRUE";
            username = "sa";
            password = "";
            driver = "org.h2.Driver";
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(driver);
            return DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException e) {
            AppLogger.error("JDBC Driver class not found: " + driver, e);
            throw new SQLException("Driver not found: " + driver, e);
        } catch (SQLException e) {
            if ("MYSQL".equals(dbType)) {
                AppLogger.warn("MySQL connection failed. Attempting fallback to H2 embedded database...");
                dbType = "H2";
                url = "jdbc:h2:./smart_email_db;MODE=MySQL;AUTO_SERVER=TRUE";
                username = "sa";
                password = "";
                driver = "org.h2.Driver";
                try {
                    Class.forName(driver);
                    return DriverManager.getConnection(url, username, password);
                } catch (ClassNotFoundException ex) {
                    throw new SQLException("H2 Driver not found", ex);
                }
            }
            throw e;
        }
    }

    public static String getDbType() {
        return dbType;
    }
}
