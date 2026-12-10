package server.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** The only place that knows the MySQL login details. Reads them from db.properties (not in Git). */
public class DBConnection {
    private final String url;
    private final String user;
    private final String password;

    public DBConnection() {
        Properties p = new Properties();
        try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties not found - copy db.properties.example and fill it in");
            }
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read db.properties", e);
        }
        url = p.getProperty("db.url");
        user = p.getProperty("db.user");
        password = p.getProperty("db.password");
        if (url == null || user == null || password == null) {
            throw new IllegalStateException("db.properties must contain db.url, db.user and db.password");
        }
    }

    /** Opens and closes one connection, so a stopped MySQL or a wrong password is found when the server starts. */
    public void testConnection() throws SQLException {
        try (Connection ignored = getConnection()) {
            // nothing to do - opening it is the test
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Starts a transaction and returns its connection. */
    public Connection beginTransaction() throws SQLException {
        Connection conn = getConnection();
        conn.setAutoCommit(false);
        return conn;
    }

    public void commit(Connection conn) throws SQLException {
        conn.commit();
        conn.setAutoCommit(true);
    }

    public void rollback(Connection conn) {
        try {
            conn.rollback();
            conn.setAutoCommit(true);
        } catch (SQLException e) {
            System.err.println("Rollback failed: " + e.getMessage());
        }
    }



}
