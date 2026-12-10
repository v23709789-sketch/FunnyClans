package me.funnyclans.database;

import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.data.InventoryData;
import me.funnyclans.utils.InventorySerialization;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.lang.reflect.Type;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.logging.Level;

public class ClanLoader {

    private final FunnyClans plugin;
    private final DatabaseManager databaseManager;

    public ClanLoader(FunnyClans plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
    }

    public List<ClanData> loadClans() {
        List<ClanData> loadedClans = new ArrayList<>();
        String sql = "SELECT clanName, ownerId, memberIds, level, balance, bases, pvpWithAllies, playerRanks, points, gpoints, offlineMessages, inventory, playerPermissions, glowColor, questProgress, activeQuests, questResetTime, playerGlowColors FROM clans";

        try (Statement stmt = databaseManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String clanName = rs.getString("clanName");
                String ownerId = rs.getString("ownerId");
                List<String> memberIds = convertCsvToMemberList(rs.getString("memberIds"));
                int level = rs.getInt("level");
                double balance = rs.getDouble("balance");
                Map<String, Location> bases = convertJsonToBases(rs.getString("bases"));
                boolean pvpWithAllies = rs.getBoolean("pvpWithAllies");
                String playerRanksJson = rs.getString("playerRanks");
                Map<String, String> playerRanks = databaseManager.getGson().fromJson(playerRanksJson, databaseManager.getPlayerRanksType());
                if (playerRanks == null) {
                    playerRanks = new HashMap<>();
                }
                int points = rs.getInt("points");
                int gpoints = 0;
                try {
                    gpoints = rs.getInt("gpoints");
                } catch (SQLException ignored) {}
                String offlineMessagesJson = rs.getString("offlineMessages");
                Map<String, List<String>> offlineMessages = databaseManager.getGson().fromJson(offlineMessagesJson, databaseManager.getOfflineMessagesType());
                if (offlineMessages == null) {
                    offlineMessages = new HashMap<>();
                }

                String inventoryBase64 = rs.getString("inventory");
                InventoryData inventoryData;

                if (inventoryBase64 != null && !inventoryBase64.isEmpty()) {
                    try {
                        ItemStack[] items = InventorySerialization.fromBase64(inventoryBase64);
                        inventoryData = new InventoryData(items);
                    } catch (IOException e) {
                        plugin.getLogger().log(Level.SEVERE, "Error deserializing clan inventory for clan: " + clanName + ". Using empty inventory.", e);
                        inventoryData = new InventoryData(new ItemStack[36]);
                    }
                } else {
                    inventoryData = new InventoryData(new ItemStack[36]);
                }

                String playerPermissionsJson = rs.getString("playerPermissions");
                Map<String, Map<String, Boolean>> playerPermissions = databaseManager.getGson().fromJson(playerPermissionsJson, databaseManager.getPlayerPermissionsType());
                if (playerPermissions == null) {
                    playerPermissions = new HashMap<>();
                }

                String glowColor = rs.getString("glowColor");

                String questProgressJson = rs.getString("questProgress");
                Map<String, Integer> questProgress = new HashMap<>();
                if (questProgressJson != null && !questProgressJson.isEmpty()) {
                    Type questProgressType = new TypeToken<Map<String, Integer>>() {}.getType();
                    questProgress = databaseManager.getGson().fromJson(questProgressJson, questProgressType);
                    if (questProgress == null) questProgress = new HashMap<>();
                }

                String activeQuestsJson = rs.getString("activeQuests");
                List<String> activeQuests = new ArrayList<>();
                if (activeQuestsJson != null && !activeQuestsJson.isEmpty()) {
                    Type activeQuestsType = new TypeToken<List<String>>() {}.getType();
                    activeQuests = databaseManager.getGson().fromJson(activeQuestsJson, activeQuestsType);
                    if (activeQuests == null) activeQuests = new ArrayList<>();
                }

                long questResetTime = 0;
                try {
                    questResetTime = rs.getLong("questResetTime");
                } catch (SQLException ignored) {}

                String playerGlowColorsJson = rs.getString("playerGlowColors");
                Map<String, String> playerGlowColorsRaw = new HashMap<>();
                if (playerGlowColorsJson != null && !playerGlowColorsJson.isEmpty()) {
                    Type glowColorsType = new TypeToken<Map<String, String>>() {}.getType();
                    playerGlowColorsRaw = databaseManager.getGson().fromJson(playerGlowColorsJson, glowColorsType);
                    if (playerGlowColorsRaw == null) playerGlowColorsRaw = new HashMap<>();
                }

                ClanData clanData = new ClanData(clanName, ownerId, memberIds, level, balance, bases, pvpWithAllies, playerRanks, points, offlineMessages, inventoryData);
                clanData.setPlayerPermissions(playerPermissions);
                clanData.setGlowColor(glowColor);
                clanData.setGPoints(gpoints);
                clanData.setQuestProgress(questProgress);
                clanData.setActiveQuests(activeQuests);
                clanData.setQuestResetTime(questResetTime);

                Map<UUID, String> playerGlowColors = new HashMap<>();
                for (Map.Entry<String, String> entry : playerGlowColorsRaw.entrySet()) {
                    try {
                        playerGlowColors.put(UUID.fromString(entry.getKey()), entry.getValue());
                    } catch (IllegalArgumentException ignored) {}
                }
                clanData.getPlayerGlowColors().putAll(playerGlowColors);

                loadedClans.add(clanData);
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error loading clans from database!", e);
        }
        return loadedClans;
    }

    private List<String> convertCsvToMemberList(String csv) {
        List<String> memberIds = new ArrayList<>();
        if (csv != null && !csv.isEmpty()) {
            String[] ids = csv.split(",");
            for (String id : ids) {
                if (!id.trim().isEmpty()) {
                    memberIds.add(id.trim());
                }
            }
        }
        return memberIds;
    }

    private Map<String, Location> convertJsonToBases(String json) {
        Map<String, Location> bases = new HashMap<>();
        if (json == null || json.isEmpty() || json.equals("{}")) {
            return bases;
        }

        try {
            Type type = new TypeToken<Map<String, Location>>() {}.getType();
            bases = databaseManager.getGson().fromJson(json, type);

            if (bases == null) {
                plugin.getLogger().warning("Failed to deserialize bases from JSON: " + json);
                return new HashMap<>();
            }
        } catch (JsonParseException e) {
            plugin.getLogger().severe("Error deserializing bases JSON: " + json);
            plugin.getLogger().log(Level.SEVERE, "Error deserializing bases JSON: " + json, e);
            return new HashMap<>();
        }
        return bases;
    }
}