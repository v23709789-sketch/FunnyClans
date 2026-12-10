package me.funnyclans.database;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.InventorySerialization;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;

public class ClanSaver {

    private final FunnyClans plugin;
    private final DatabaseManager databaseManager;

    public ClanSaver(FunnyClans plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
    }

    public void saveClan(ClanData clan) {
        String sql = "INSERT INTO clans (clanName, ownerId, memberIds, level, balance, bases, pvpWithAllies, playerRanks, points, gpoints, offlineMessages, inventory, playerPermissions, glowColor, questProgress, activeQuests, questResetTime, playerGlowColors) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT(clanName) DO UPDATE SET " +
                "ownerId = excluded.ownerId, " +
                "memberIds = excluded.memberIds, " +
                "level = excluded.level, " +
                "balance = excluded.balance, " +
                "bases = excluded.bases, " +
                "pvpWithAllies = excluded.pvpWithAllies, " +
                "playerRanks = excluded.playerRanks, " +
                "points = excluded.points, " +
                "gpoints = excluded.gpoints, " +
                "offlineMessages = excluded.offlineMessages, " +
                "inventory = excluded.inventory, " +
                "playerPermissions = excluded.playerPermissions, " +
                "glowColor = excluded.glowColor, " +
                "questProgress = excluded.questProgress, " +
                "activeQuests = excluded.activeQuests, " +
                "questResetTime = excluded.questResetTime, " +
                "playerGlowColors = excluded.playerGlowColors";

        try (PreparedStatement pstmt = databaseManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, clan.getClanName());
            pstmt.setString(2, clan.getOwnerId());
            pstmt.setString(3, convertMemberListToCsv(clan.getMemberIds()));
            pstmt.setInt(4, clan.getLevel());
            pstmt.setDouble(5, clan.getBalance());
            pstmt.setString(6, convertBasesToJson(clan.getBases()));
            pstmt.setBoolean(7, clan.isPvpWithAllies());
            pstmt.setString(8, databaseManager.getGson().toJson(clan.getPlayerRanks()));
            pstmt.setInt(9, clan.getPoints());
            pstmt.setInt(10, clan.getGPoints());
            pstmt.setString(11, databaseManager.getGson().toJson(clan.getOfflineMessages()));

            String inventoryBase64 = null;
            if (clan.getInventoryData() != null && clan.getInventoryData().getItems() != null) {
                inventoryBase64 = InventorySerialization.toBase64(clan.getInventoryData().getItems());
            }
            pstmt.setString(12, inventoryBase64);
            pstmt.setString(13, databaseManager.getGson().toJson(clan.getPlayerPermissions()));
            pstmt.setString(14, clan.getGlowColor());
            pstmt.setString(15, databaseManager.getGson().toJson(clan.getQuestProgress()));
            pstmt.setString(16, databaseManager.getGson().toJson(clan.getActiveQuests()));
            pstmt.setLong(17, clan.getQuestResetTime());
            pstmt.setString(18, databaseManager.getGson().toJson(clan.getPlayerGlowColors()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Error saving clan: " + clan.getClanName());
            plugin.getLogger().log(Level.SEVERE, "Error saving clan: " + clan.getClanName(), e);
        }
    }

    private String convertMemberListToCsv(java.util.List<String> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return "";
        }
        return String.join(",", memberIds);
    }

    private String convertBasesToJson(java.util.Map<String, org.bukkit.Location> bases) {
        if (bases == null || bases.isEmpty()) {
            return "{}";
        }
        return databaseManager.getGson().toJson(bases);
    }
}