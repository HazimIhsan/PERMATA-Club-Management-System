package com.permata.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Reusable JDBC connection helper for XAMPP MySQL (permata_db).
 * Reads connection settings cleanly from classpath db.properties (with optional environment overrides)
 * and is strictly used by DAO classes — never accessed from JSP views.
 */
public final class DbConnection {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/permata_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kuala_Lumpur&useUnicode=true&characterEncoding=UTF-8";
    private static final String DEFAULT_USERNAME = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String DRIVER;
    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = DbConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to read " + PROPERTIES_FILE + ": " + e.getMessage());
        }

        DRIVER = firstNonEmpty(System.getenv("PERMATA_DB_DRIVER"), props.getProperty("db.driver"), DEFAULT_DRIVER);
        URL = firstNonEmpty(System.getenv("PERMATA_DB_URL"), props.getProperty("db.url"), DEFAULT_URL);
        USERNAME = firstNonEmpty(System.getenv("PERMATA_DB_USER"), props.getProperty("db.username"), DEFAULT_USERNAME);

        String envPass = System.getenv("PERMATA_DB_PASS");
        if (envPass != null) {
            PASSWORD = envPass;
        } else if (props.containsKey("db.password")) {
            PASSWORD = props.getProperty("db.password", DEFAULT_PASSWORD);
        } else {
            PASSWORD = DEFAULT_PASSWORD;
        }

        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL JDBC Driver not found on classpath: " + DRIVER);
        }
    }

    private DbConnection() {
    }

    /**
     * Opens a fresh JDBC Connection to permata_db using configured properties.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static String getConfiguredUrl() {
        return URL;
    }

    /**
     * Computes lowercase SHA-256 hex digest for password verification against users.password_hash.
     */
    public static String sha256Hex(String input) {
        if (input == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    private static String firstNonEmpty(String... candidates) {
        for (String c : candidates) {
            if (c != null && !c.trim().isEmpty()) {
                return c.trim();
            }
        }
        return "";
    }
}
