package me.funnyclans.database;

import me.funnyclans.FunnyClans;

import java.sql.*;

public class TableManager {

    private final FunnyClans plugin;
    private final DatabaseManager databaseManager;

    public TableManager(FunnyClans plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
    }

    public void createTables() throws SQLException {
        createClansTable();
        addOfflineMessagesColumnIfMissing();
        addStorageContentsColumnIfMissing();
        addGlowColorColumnIfMissing();
        addPlayerPermissionsColumnIfMissing();
    }

    private void createClansTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS clans (" +
                "clanName TEXT PRIMARY KEY," +
                "ownerId TEXT NOT NULL," +
                "memberIds TEXT," +
                "level INTEGER DEFAULT 1," +
                "balance REAL DEFAULT 0.0," +
                "bases TEXT," +
                "pvpWithAllies BOOLEAN DEFAULT 0," +
                "playerRanks TEXT," +
                "points INTEGER DEFAULT 0," +
                "offlineMessages TEXT DEFAULT '{}'," +
                "inventory TEXT," +
                "playerPermissions TEXT DEFAULT '{}'" +
                ");";

        try (Statement stmt = databaseManager.getConnection().createStatement()) {
            stmt.execute(sql);
            plugin.getLogger().info("Clans table checked/created.");
        }
    }

    private void addOfflineMessagesColumnIfMissing() throws SQLException {
        DatabaseMetaData md = databaseManager.getConnection().getMetaData();
        ResultSet rs = md.getColumns(null, null, "clans", "offlineMessages");
        if (!rs.next()) {
            String alterSql = "ALTER TABLE clans ADD COLUMN offlineMessages TEXT DEFAULT '{}'";
            try (Statement stmt = databaseManager.getConnection().createStatement()) {
                stmt.execute(alterSql);
                plugin.getLogger().info("Added 'offlineMessages' column to clans table.");
            }
        }
        rs.close();
    }

    private void addStorageContentsColumnIfMissing() throws SQLException {
        DatabaseMetaData md = databaseManager.getConnection().getMetaData();
        ResultSet rs = md.getColumns(null, null, "clans", "inventory");
        if (!rs.next()) {
            String alterSql = "ALTER TABLE clans ADD COLUMN inventory TEXT";
            try (Statement stmt = databaseManager.getConnection().createStatement()) {
                stmt.execute(alterSql);
                plugin.getLogger().info("Added 'inventory' column to clans table.");
            }
        }
        rs.close();
    }

    private void addGlowColorColumnIfMissing() throws SQLException {
        DatabaseMetaData md = databaseManager.getConnection().getMetaData();
        ResultSet rs = md.getColumns(null, null, "clans", "glowColor");
        if (!rs.next()) {
            String alterSql = "ALTER TABLE clans ADD COLUMN glowColor TEXT DEFAULT 'NONE'";
            try (Statement stmt = databaseManager.getConnection().createStatement()) {
                stmt.execute(alterSql);
                plugin.getLogger().info("Added 'glowColor' column to clans table.");
            }
        }
        rs.close();
    }

    private void addPlayerPermissionsColumnIfMissing() throws SQLException {
        DatabaseMetaData md = databaseManager.getConnection().getMetaData();
        ResultSet rs = md.getColumns(null, null, "clans", "playerPermissions");
        if (!rs.next()) {
            String alterSql = "ALTER TABLE clans ADD COLUMN playerPermissions TEXT DEFAULT '{}'";
            try (Statement stmt = databaseManager.getConnection().createStatement()) {
                stmt.execute(alterSql);
                plugin.getLogger().info("Added 'playerPermissions' column to clans table.");
            }
        }
        rs.close();
    }
}