package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.logging.Logger;

public class ClanData {

    public String clanName;
    public String ownerId;
    private List<String> memberIds;
    private int level;
    private double balance;
    public Map<String, Location> bases;
    private boolean pvpWithAllies;
    public Map<String, String> playerRanks;
    private int points;
    public FunnyClans plugin = FunnyClans.getInstance();
    private Map<String, List<String>> offlineMessages = new HashMap<>();
    public transient Logger logger;

    private InventoryData inventoryData;
    private String glowColor = "NONE";
    public String lastGlowColor = "RED";
    public Map<UUID, Color> memberGlowColors = new HashMap<>();
    private Map<String, Map<String, Boolean>> playerPermissions = new HashMap<>();
    public long creationDate;

    public ClanData(String clanName, String ownerId, long creationDate) {
        this.clanName = clanName;
        this.ownerId = ownerId;
        this.memberIds = new ArrayList<>();
        this.memberIds.add(ownerId);
        this.level = 1;
        this.balance = 0.0;
        this.bases = new HashMap<>();
        this.pvpWithAllies = false;
        this.playerRanks = new HashMap<>();
        this.playerRanks.put(ownerId, "OWNER");
        this.points = 0;
        int storageSize = plugin.getConfigManager().getStorageSize();
        this.inventoryData = new InventoryData(new ItemStack[storageSize]);
        this.creationDate = creationDate;
    }

    public ClanData(String clanName, String ownerId, long creationDate, int storageSize) {
        this.clanName = clanName;
        this.ownerId = ownerId;
        this.memberIds = new ArrayList<>();
        this.memberIds.add(ownerId);
        this.level = 1;
        this.balance = 0.0;
        this.bases = new HashMap<>();
        this.pvpWithAllies = false;
        this.playerRanks = new HashMap<>();
        this.playerRanks.put(ownerId, "OWNER");
        this.points = 0;
        this.inventoryData = new InventoryData(new ItemStack[storageSize]);
        this.creationDate = creationDate;
    }

    public ClanData(String clanName, String ownerId, List<String> memberIds, int level, double balance,
                    Map<String, Location> bases, boolean pvpWithAllies, Map<String, String> playerRanks,
                    int points, Map<String, List<String>> offlineMessages, InventoryData inventoryData,
                    List<ItemStack> storageContents) {
        this.clanName = clanName;
        this.ownerId = ownerId;
        this.memberIds = (memberIds != null) ? new ArrayList<>(memberIds) : new ArrayList<>();
        this.level = level;
        this.balance = balance;
        this.bases = (bases != null) ? new HashMap<>(bases) : new HashMap<>();
        this.pvpWithAllies = pvpWithAllies;
        this.playerRanks = (playerRanks != null) ? new HashMap<>(playerRanks) : new HashMap<>();
        this.points = points;
        this.offlineMessages = (offlineMessages != null) ? new HashMap<>(offlineMessages) : new HashMap<>();
        this.inventoryData = inventoryData;
        this.creationDate = 0L;
        this.glowColor = "NONE";
        this.playerPermissions = new HashMap<>();
    }

    public String getClanName() {
        return clanName;
    }

    public String getLastGlowColor() {
        return lastGlowColor == null ? "RED" : lastGlowColor;
    }

    public void setLastGlowColor(String lastGlowColor) {
        this.lastGlowColor = lastGlowColor;
    }

    public void setClanName(String clanName) {
        this.clanName = clanName;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public List<String> getMemberIds() {
        return memberIds;
    }

    public int getLevel() {
        return level;
    }

    public String getName() {
        return clanName;
    }

    public double getBalance() {
        return balance;
    }

    public Map<String, Location> getBases() {
        return bases;
    }

    public boolean isPvpWithAllies() {
        return pvpWithAllies;
    }

    public Map<String, String> getPlayerRanks() {
        return playerRanks;
    }

    public void setPvpWithAllies(boolean pvpWithAllies) {
        this.pvpWithAllies = pvpWithAllies;
    }

    public Location getBase(String baseName) {
        return bases.get(baseName);
    }

    public boolean addMember(String memberId) {
        int maxMembers = plugin.getConfigManager().getMaxClanMembers(this.level);
        if (memberIds.size() >= maxMembers) {
            return false;
        }
        memberIds.add(memberId);
        if (!playerRanks.containsKey(memberId)) {
            playerRanks.put(memberId, "MEMBER");
        }
        return true;
    }

    public boolean removeBase(String baseName) {
        if (bases.containsKey(baseName)) {
            bases.remove(baseName);
            return true;
        }
        return false;
    }

    public void addBalance(double amount) {
        this.balance += amount;
    }

    public void setMemberIds(List<String> memberIds) {
        this.memberIds = memberIds;
    }

    public boolean withdrawBalance(double amount) {
        if (this.balance >= amount) {
            this.balance -= amount;
            return true;
        }
        return false;
    }

    public boolean isMember(String playerId) {
        return memberIds.contains(playerId);
    }

    public String getPlayerRank(String playerId) {
        return playerRanks.getOrDefault(playerId, "MEMBER");
    }

    public boolean setPlayerRank(String playerId, String rankName) {
        if (rankName.equalsIgnoreCase("OWNER")) return false;
        playerRanks.put(playerId, rankName.toUpperCase());
        return true;
    }

    public boolean addBase(String baseName, Location location) {
        int maxBases = FunnyClans.getInstance().getConfigManager().getMaxBases(this.getLevel());
        if (bases.size() >= maxBases) {
            return false;
        }
        bases.put(baseName, location);
        return true;
    }

    public void sendMessage(String message) {
        for (String memberUUID : memberIds) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberUUID));
            if (member != null && member.isOnline()) {
                member.sendMessage(message);
            }
        }
    }

    public List<String> getMembers() {
        return new ArrayList<>(memberIds);
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public void addPoints(int amount) {
        this.points += amount;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public Map<String, List<String>> getOfflineMessages() {
        return new HashMap<>(offlineMessages);
    }

    public List<String> retrieveAndClearOfflineMessagesForPlayer(String playerId) {
        List<String> messages = offlineMessages.remove(playerId);
        return (messages != null) ? messages : Collections.emptyList();
    }

    public InventoryData getInventoryData() {
        return inventoryData;
    }

    public void setInventoryData(InventoryData inventoryData) {
        this.inventoryData = inventoryData;
    }

    public String getGlowColor() {
        return glowColor == null ? "NONE" : glowColor;
    }

    public void setGlowColor(String glowColor) {
        this.glowColor = glowColor == null ? "NONE" : glowColor.toUpperCase();
    }

    public Map<UUID, Color> getMemberGlowColors() {
        return memberGlowColors;
    }

    public void setMemberGlowColor(UUID targetUUID, Color color) {
        memberGlowColors.put(targetUUID, color);
    }

    public Map<String, Map<String, Boolean>> getPlayerPermissions() {
        return playerPermissions;
    }

    public void setPlayerPermissions(Map<String, Map<String, Boolean>> playerPermissions) {
        this.playerPermissions = playerPermissions != null ? playerPermissions : new HashMap<>();
    }

    public boolean hasPlayerPermission(String playerId, String permission) {
        if (playerId.equals(ownerId)) {
            return true;
        }

        Map<String, Boolean> perms = playerPermissions.get(playerId);
        if (perms == null) {
            return getDefaultPermissions(permission);
        }

        return perms.getOrDefault(permission, getDefaultPermissions(permission));
    }

    public void setPlayerPermission(String playerId, String permission, boolean value) {
        Map<String, Boolean> perms = playerPermissions.computeIfAbsent(playerId, k -> new HashMap<>());
        perms.put(permission, value);
    }

    private boolean getDefaultPermissions(String permission) {
        switch (permission) {
            case "deposit":
                return true;
            default:
                return false;
        }
    }
}