package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import me.funnyclans.config.ConfigManager;
import org.bukkit.entity.Player;

import java.util.*;

public class ClanManager {

    private final FunnyClans plugin;
    private final Map<String, ClanData> clans = new HashMap<>();
    private final Map<String, String> playerClanMap = new HashMap<>();
    private final Map<UUID, String> playerInvitations = new HashMap<>();
    private final Map<UUID, String> clansWaitingForDeletion = new HashMap<>();
    private final ConfigManager configManager;
    private Map<String, Integer> mobPointsMap = new HashMap<>();

    private final ClanCreator clanCreator;
    private final ClanDeleter clanDeleter;
    private final ClanInviter clanInviter;
    private final ClanEconomy clanEconomy;
    private final ClanPointsHandler clanPointsHandler;
    private final ClanUpgradeHandler clanUpgradeHandler;

    public ClanManager(FunnyClans plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.clanCreator = new ClanCreator(plugin, this);
        this.clanDeleter = new ClanDeleter(plugin, this);
        this.clanInviter = new ClanInviter(plugin, this);
        this.clanEconomy = new ClanEconomy(plugin, this);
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
        plugin.getLogger().info("Saving clans to database...");
        for (ClanData clan : clans.values()) {
            plugin.getDatabaseManager().saveClan(clan);
        }
        plugin.getLogger().info("Saved all clans.");
    }

    public void addClanToMemory(ClanData clan) {
        clans.put(clan.getClanName().toLowerCase(), clan);
        for (String memberId : clan.getMemberIds()) {
            playerClanMap.put(memberId, clan.getClanName());
        }
    }

    public void removeClanFromMemory(ClanData clan) {
        clans.remove(clan.getClanName().toLowerCase());
        for (String memberId : clan.getMemberIds()) {
            playerClanMap.remove(memberId);
        }
    }

    public boolean createClan(Player player, String clanName) {
        return clanCreator.createClan(player, clanName);
    }

    public boolean deleteClan(String clanName) {
        return clanDeleter.deleteClan(clanName);
    }

    public boolean invitePlayer(Player inviter, ClanData clan, String invitedPlayerId) {
        return clanInviter.invitePlayer(inviter, clan, invitedPlayerId);
    }

    public boolean acceptInvite(Player player, String clanName) {
        return clanInviter.acceptInvite(player, clanName);
    }

    public boolean declineInvite(Player player, String clanName) {
        return clanInviter.declineInvite(player, clanName);
    }

    public void clearPendingInvitation(UUID playerId) {
        playerInvitations.remove(playerId);
    }

    public boolean investClanMoney(Player player, String clanName, double amount) {
        return clanEconomy.investClanMoney(player, clanName, amount);
    }

    public boolean withdrawClanMoney(Player player, String clanName, double amount) {
        return clanEconomy.withdrawClanMoney(player, clanName, amount);
    }

    public void initiateClanDeletion(Player player, ClanData clan) {
        clansWaitingForDeletion.put(player.getUniqueId(), clan.getClanName());
    }

    public boolean confirmClanDeletion(Player player) {
        String clanName = clansWaitingForDeletion.get(player.getUniqueId());
        if (clanName == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-delete-no-confirmation");
            return false;
        }

        ClanData clan = getClan(clanName);
        if (clan == null) {
            clansWaitingForDeletion.remove(player.getUniqueId());
            return false;
        }

        if (!clan.getOwnerId().equals(player.getUniqueId().toString())) {
            plugin.sendPrefixedErrorMessage(player, "clan-delete-permission-denied");
            return false;
        }

        boolean success = deleteClan(clanName);
        if (success) {
            plugin.sendPrefixedMessage(player, "clan-delete-success");
        }
        clansWaitingForDeletion.remove(player.getUniqueId());
        return success;
    }

    public void cancelClanDeletion(Player player) {
        String clanName = clansWaitingForDeletion.remove(player.getUniqueId());
        if (clanName != null) {
            plugin.sendPrefixedMessage(player, "clan-delete-cancelled",
                    "{clan}", clanName);
        }
    }

    public void addPointsForMobKill(ClanData clan, org.bukkit.entity.EntityType entityType, Player killer) {
        clanPointsHandler.addPointsForMobKill(clan, entityType, killer);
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

        plugin.getDatabaseManager().saveClan(clan);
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

    public ClanData getClanByName(String clanName) {
        return clans.get(clanName);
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

    public Map<UUID, String> getClansWaitingForDeletion() {
        return clansWaitingForDeletion;
    }

    private String stripColorCodes(String text) {
        if (text == null) return "";
        return text.replaceAll("[&§][0-9a-fk-or]", "").trim();
    }

    private void loadMobPoints() {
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