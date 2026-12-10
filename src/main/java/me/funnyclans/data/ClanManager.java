package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import me.funnyclans.config.ConfigManager;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ClanManager {

    private final FunnyClans plugin;
    private final Map<String, ClanData> clans = new HashMap<>();
    private final Map<String, String> playerClanMap = new HashMap<>();
    private final Map<UUID, String> playerInvitations = new HashMap<>();
    private final ConfigManager configManager;
    private Map<String, Integer> mobPointsMap = new HashMap<>();

    private final ClanCreator clanCreator;
    private final ClanDeleter clanDeleter;
    private final ClanInviter clanInviter;
    public final ClanEconomy clanEconomy;
    private final ClanPointsHandler clanPointsHandler;
    private final ClanUpgradeHandler clanUpgradeHandler;
    private final Map<UUID, ClanData> clansById = new ConcurrentHashMap<>();

    public ClanManager(FunnyClans plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.clanCreator = new ClanCreator(plugin, this);
        this.clanDeleter = new ClanDeleter(plugin, this);
        this.clanInviter = new ClanInviter(plugin, this);
        this.clanEconomy = new ClanEconomy(plugin);
        this.clanPointsHandler = new ClanPointsHandler(plugin, this);
        this.clanUpgradeHandler = new ClanUpgradeHandler(plugin, this);
        loadMobPoints();
    }

    public void loadAllClans() {
        plugin.getLogger().info("Loading clans from database...");
        List<ClanData> loadedClans = plugin.getDatabaseManager().loadClans();
        for (ClanData clan : loadedClans) {
            addClanToMemory(clan);
        }
        plugin.getLogger().info("Loaded " + clans.size() + " clans.");
    }

    public void saveAllClans() {
        plugin.getLogger().info("Saving " + clans.size() + " clans to database...");
        for (ClanData clan : clans.values()) {
            plugin.getDatabaseManager().saveClan(clan);
        }
        plugin.getLogger().info("Saved all clans.");
    }

    public void addClanToMemory(ClanData clan) {
        clans.put(clan.getClanName().toLowerCase(), clan);
        clansById.put(clan.getUniqueId(), clan);
        for (String memberId : clan.getMemberIds()) {
            playerClanMap.put(memberId, clan.getClanName());
        }
    }

    public ClanPointsHandler getClanPointsHandler() {
        return clanPointsHandler;
    }

    public void removeClanFromMemory(ClanData clan) {
        clans.remove(clan.getClanName().toLowerCase());
        clansById.remove(clan.getUniqueId());
        for (String memberId : clan.getMemberIds()) {
            playerClanMap.remove(memberId);
        }
    }

    public ClanData getClanById(UUID clanId) {
        return clansById.get(clanId);
    }

    public boolean createClan(Player player, String clanName) {
        return clanCreator.createClan(player, clanName);
    }

    public void deleteClan(String clanName) {
        clanDeleter.deleteClan(clanName);
    }

    public void invitePlayer(Player inviter, ClanData clan, String invitedPlayerId) {
        clanInviter.invitePlayer(inviter, clan, invitedPlayerId);
    }

    public void acceptInvite(Player player, String clanName) {
        clanInviter.acceptInvite(player, clanName);
    }

    public void declineInvite(Player player, String clanName) {
        clanInviter.declineInvite(player, clanName);
    }

    public void clearPendingInvitation(UUID playerId) {
        playerInvitations.remove(playerId);
    }

    public void checkAndUpgradeClan(ClanData clan) {
        clanUpgradeHandler.checkAndUpgradeClan(clan);
    }

    public void renameClan(ClanData clan, String newName) {
        String oldName = clan.getClanName();
        clans.remove(oldName.toLowerCase());
        clan.setClanName(newName);
        clans.put(newName.toLowerCase(), clan);

        for (String memberId : clan.getMemberIds()) {
            playerClanMap.put(memberId, newName);
        }

        plugin.getDatabaseManager().updateClanName(oldName, clan);
    }

    public ClanData getClan(String clanName) {
        ClanData clan = clans.get(clanName.toLowerCase());
        if (clan == null) {
            String cleanClanName = stripColorCodes(clanName).toLowerCase();
            for (Map.Entry<String, ClanData> entry : clans.entrySet()) {
                String storedClanName = entry.getKey();
                String cleanStoredName = stripColorCodes(storedClanName).toLowerCase();
                if (cleanStoredName.equals(cleanClanName)) {
                    return entry.getValue();
                }
            }
        }
        return clan;
    }

    public ClanData getClanByPlayer(String playerUUID) {
        String clanName = playerClanMap.get(playerUUID);
        return (clanName == null) ? null : getClan(clanName);
    }

    public boolean isPlayerInClan(String playerUUID) {
        return playerClanMap.containsKey(playerUUID);
    }

    public Map<String, ClanData> getClans() {
        return clans;
    }

    public Map<String, String> getPlayerClanMap() {
        return playerClanMap;
    }

    public Map<UUID, String> getPlayerInvitations() {
        return playerInvitations;
    }



    private String stripColorCodes(String text) {
        if (text == null) return "";
        return text.replaceAll("[&§][0-9a-fk-or]", "").trim();
    }

    public void loadMobPoints() {
        Map<String, Integer> mobPoints = configManager.getMobPointValues();
        if (mobPoints == null) {
            plugin.getLogger().warning("Mob points configuration is missing or invalid. Mob points will not be awarded.");
            this.mobPointsMap = new HashMap<>();
        } else {
            this.mobPointsMap = mobPoints;
        }
    }

    public Map<String, Integer> getMobPointsMap() {
        return mobPointsMap;
    }
}