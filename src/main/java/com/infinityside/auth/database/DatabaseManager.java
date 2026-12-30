package com.infinityside.auth.database;

import com.infinityside.auth.InfinityAuth;

import java.io.File;
import java.sql.*;
import java.util.UUID;

public class DatabaseManager {
    private final InfinityAuth plugin;
    private Connection connection;

    public DatabaseManager(InfinityAuth plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        try {
            File dataFolder = plugin.getDataFolder();
            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }
            String dbFile = plugin.getConfig().getString("database.file", "accounts.db");
            String url = "jdbc:sqlite:" + new File(dataFolder, dbFile).getAbsolutePath();
            connection = DriverManager.getConnection(url);

            try (Statement stmt = connection.createStatement()) {
                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS accounts (
                        uuid TEXT PRIMARY KEY,
                        username TEXT NOT NULL,
                        password_hash TEXT NOT NULL,
                        ip_address TEXT,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        last_login TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    );
                """);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to initialize database: " + e.getMessage());
        }
    }

    public boolean isRegistered(UUID uuid) {
        String sql = "SELECT 1 FROM accounts WHERE uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            plugin.getLogger().severe("DB Error: " + e.getMessage());
            return false;
        }
    }

    public void registerAccount(UUID uuid, String username, String passwordHash, String ip) {
        String sql = "INSERT INTO accounts (uuid, username, password_hash, ip_address) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setString(2, username);
            ps.setString(3, passwordHash);
            ps.setString(4, ip);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to register account: " + e.getMessage());
        }
    }

    public String getPasswordHash(UUID uuid) {
        String sql = "SELECT password_hash FROM accounts WHERE uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("password_hash");
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to get password hash: " + e.getMessage());
        }
        return null;
    }

    public void updateLastLogin(UUID uuid, String ip) {
        String sql = "UPDATE accounts SET last_login = CURRENT_TIMESTAMP, ip_address = ? WHERE uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, ip);
            ps.setString(2, uuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to update last login: " + e.getMessage());
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Error closing database: " + e.getMessage());
        }
    }
}
