package me.funnyclans.config;

import me.funnyclans.FunnyClans;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;

public class ConfigManager {

    private final FunnyClans plugin;
    private FileConfiguration config;
    private FileConfiguration clanLevelsConfig;
    private FileConfiguration mobPointsConfig;
    private File configFile;
    private File clanLevelsFile;
    public File mobPointsFile;

    private int maxClanMembers;
    private int maxClanBases;
    private int maxClanNameLength;
    private Map<String, ClanRankConfig> clanRankConfigs = new HashMap<>();
    private String clanChatMessageFormat;
    private int storageSize;
    private String storageTitle;
    private Map<String, Integer> mobPointValues;
    private boolean storageEnabled;

    public ConfigManager(FunnyClans plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) {
            if (dataFolder.mkdirs()) {
                plugin.getLogger().info("Created data folder.");
            } else {
                plugin.getLogger().severe("Failed to create data folder!");
            }
        }

        configFile = new File(dataFolder, "config.yml");
        if (!configFile.exists()) {
            plugin.getLogger().info("Creating config.yml...");
            plugin.saveResource("config.yml", false);
        }

        config = YamlConfiguration.loadConfiguration(configFile);

        loadValues();
        loadClanLevelsConfig();
        loadMobPointsConfig();
        loadClanRankConfigs();

        plugin.getLogger().info("Config loaded successfully.");
        clanChatMessageFormat = config.getString("clan-chat-format", "&8[&3Clan&8] &b%playerName%&7: &f%message%");

        storageSize = 54;
        storageTitle = "&aХранилище клана";
        storageEnabled = config.getBoolean("storage.enabled", true);
    }

    public String getClanChatMessageFormat() {
        return clanChatMessageFormat;
    }

    public void loadClanLevelsConfig() {
        File dataFolder = plugin.getDataFolder();
        clanLevelsFile = new File(dataFolder, "clan-levels.yml");
        if (!clanLevelsFile.exists()) {
            plugin.getLogger().info("Creating clan-levels.yml...");
            plugin.saveResource("clan-levels.yml", false);
        }

        clanLevelsConfig = YamlConfiguration.loadConfiguration(clanLevelsFile);
        plugin.getLogger().info("Clan Levels Config loaded successfully.");
    }

    public void saveConfig() {
        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save config.yml!", e);
        }
    }

    public int getDefaultLockedSlotsStart() {
        return config.getInt("storage.default-locked-slots.start", 5);
    }

    public int getDefaultLockedSlotsEnd() {
        return config.getInt("storage.default-locked-slots.end", 45);
    }

    public void saveClanLevelsConfig() {
        try {
            clanLevelsConfig.save(clanLevelsFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save clan-levels.yml!", e);
        }
    }

    public void loadMobPointsConfig() {
        File dataFolder = plugin.getDataFolder();
        mobPointsFile = new File(dataFolder, "mob-points.yml");
        if (!mobPointsFile.exists()) {
            plugin.getLogger().info("Creating mob-points.yml...");
            plugin.saveResource("mob-points.yml", false);
        }
        mobPointsConfig = YamlConfiguration.loadConfiguration(mobPointsFile);
        if (mobPointsConfig == null) {
            plugin.getLogger().severe("Failed to load mob-points.yml! mobPointsConfig is null.");
        } else {
            plugin.getLogger().info("Successfully loaded mob-points.yml configuration.");
            loadMobPointsValues();
            plugin.getLogger().info("Mob Points Config loaded successfully.");
        }
    }

    private void loadMobPointsValues() {
        mobPointValues = new HashMap<>();
        if (mobPointsConfig != null) {
            for (String entityName : mobPointsConfig.getKeys(false)) {
                if (mobPointsConfig.isInt(entityName)) {
                    mobPointValues.put(entityName.toUpperCase(), mobPointsConfig.getInt(entityName, 0));
                } else {
                    plugin.getLogger().warning("Invalid value for mob '" + entityName + "' in mob-points.yml. Expected an integer, but got something else. Skipping.");
                }
            }
        } else {
            plugin.getLogger().warning("mobPointsConfig is null! Could not load mob points.");
        }
    }

    public Map<String, Integer> getMobPointValues() {
        return mobPointValues;
    }

    public int getMaxClanLevel() {
        ConfigurationSection clanLevelsSection = clanLevelsConfig.getConfigurationSection("clan-levels");
        if (clanLevelsSection == null) return 1;

        Set<String> levelKeys = clanLevelsSection.getKeys(false);
        int maxLevel = 0;
        for (String levelKey : levelKeys) {
            if (levelKey.startsWith("level")) {
                try {
                    int level = Integer.parseInt(levelKey.substring(5));
                    maxLevel = Math.max(maxLevel, level);
                } catch (NumberFormatException e) {
                }
            }
        }
        return maxLevel;
    }

    private void loadValues() {
        maxClanMembers = config.getInt("max-clan-members", 10);
        maxClanBases = config.getInt("max-clan-bases", 3);
        maxClanNameLength = config.getInt("max-clan-name-length", 16);
    }

    public void loadClanRankConfigs() {
        clanRankConfigs = new HashMap<>();
        if (config == null || !config.isConfigurationSection("clan-ranks")) return;

        ConfigurationSection ranksSection = config.getConfigurationSection("clan-ranks");
        if (ranksSection != null) {
            for (String rankName : ranksSection.getKeys(false)) {
                if (ranksSection.isConfigurationSection(rankName)) {
                    ConfigurationSection rankSection = ranksSection.getConfigurationSection(rankName);
                    if (rankSection != null) {
                        String displayName = rankSection.getString("display-name", rankName);
                        if (displayName == null) displayName = rankName;
                        int priority = rankSection.getInt("priority", 0);
                        Map<String, Boolean> permissions = new HashMap<>();
                        if (rankSection.isConfigurationSection("permissions")) {
                            ConfigurationSection permissionsSection = rankSection.getConfigurationSection("permissions");
                            if (permissionsSection != null) {
                                for (String permission : permissionsSection.getKeys(false)) {
                                    if (permission != null) {
                                        permissions.put(permission, permissionsSection.getBoolean(permission, false));
                                    }
                                }
                            }
                        }
                        clanRankConfigs.put(rankName.toUpperCase(), new ClanRankConfig(rankName.toUpperCase(), displayName, priority, permissions));
                    }
                }
            }
        }
    }

    public void saveClanRanksConfig() {
        if (config == null) {
            plugin.getLogger().severe("Config file is null, cannot save clan ranks.");
            return;
        }

        config.set("clan-ranks", null);

        ConfigurationSection ranksSection = config.createSection("clan-ranks");
        for (ClanRankConfig rank : clanRankConfigs.values()) {
            ConfigurationSection rankSection = ranksSection.createSection(rank.getName());
            rankSection.set("display-name", rank.getDisplayName());
            rankSection.set("priority", rank.getPriority());

            ConfigurationSection permissionsSection = rankSection.createSection("permissions");
            if (permissionsSection == null) {
                permissionsSection = rankSection.createSection("permissions");
            }
            Map<String, Boolean> currentPermissions = rank.getPermissions();
            for (Map.Entry<String, Boolean> entry : currentPermissions.entrySet()) {
                permissionsSection.set(entry.getKey(), entry.getValue());
            }
        }
        saveConfig();
    }

    public FileConfiguration getConfig() {
        return config;
    }

    public FileConfiguration getClanLevelsConfig() {
        return clanLevelsConfig;
    }

    public int getDefaultClanLevel() {
        return config.getInt("default-clan-level", 1);
    }

    public int getMaxClanMembers() {
        return maxClanMembers;
    }

    public int getMaxClanMembers(int level) {
        if (level <= 0) return maxClanMembers;

        String path = "clan-levels.level" + level + ".max-members";
        if (!clanLevelsConfig.isSet(path)) {
            return clanLevelsConfig.getInt("clan-levels.default.max-members", maxClanMembers);
        }
        return clanLevelsConfig.getInt(path);
    }

    public int getMaxClanNameLength() {
        return maxClanNameLength;
    }

    public String getCurrencyName() {
        return config.getString("currency-name", "монеток");
    }

    public boolean isDefaultPvpWithAllies() {
        return config.getBoolean("default-pvp-with-allies", false);
    }

    public int getMaxClanBases() {
        return maxClanBases;
    }

    public int getMaxBases(int level) {
        String path = "clan-levels.level" + level + ".max-bases";
        return clanLevelsConfig.getInt(path, clanLevelsConfig.getInt("clan-levels.default.max-bases"));
    }

    public boolean isDeleteClanConfirmationRequired() {
        return config.getBoolean("delete-clan-confirmation-required", true);
    }

    public boolean shouldSendPointsMessages() {
        return config.getBoolean("messages.send-points-messages", true);
    }

    public Map<String, ClanRankConfig> getClanRankConfigs() {
        return clanRankConfigs;
    }

    public int getMaxBalanceCapacity(int level) {
        String path = "clan-levels.level" + level + ".max-balance-capacity";
        if (!clanLevelsConfig.isSet(path)) {
            return clanLevelsConfig.getInt("clan-levels.default.max-balance-capacity");
        }
        return clanLevelsConfig.getInt(path);
    }

    public int getUpgradePoints(int currentLevel) {
        String path = "clan-levels.level" + currentLevel + ".upgrade-points";
        return clanLevelsConfig.getInt(path, clanLevelsConfig.getInt("clan-levels.default.upgrade-points", 5000));
    }

    public int getPointsPerBlockBreak() {
        return config.getInt("points.per-block-break", 10);
    }

    public int getPointsPerPlayerKill() {
        return config.getInt("points.per-player-kill", 100);
    }

    public int getStorageSize() {
        return storageSize;
    }

    public int getStorageSlots(int level) {
        String path = "clan-levels.level" + level + ".storage-slots";
        if (!clanLevelsConfig.isSet(path)) {
            return clanLevelsConfig.getInt("clan-levels.default.storage-slots");
        }
        return clanLevelsConfig.getInt(path);
    }

    public String getStorageTitle() {
        return storageTitle;
    }

    public double getClanCreationCost() {
        return config.getDouble("clan-creation-cost", 0.0);
    }

    public boolean isStorageEnabled() {
        return storageEnabled;
    }
}