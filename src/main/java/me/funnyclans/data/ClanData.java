package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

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
    public UUID uniqueId = UUID.randomUUID();

    private InventoryData inventoryData;
    private String glowColor = "NONE";
    public String lastGlowColor = "RED";
    private Map<String, Map<String, Boolean>> playerPermissions = new HashMap<>();
    public long creationDate;
    private int gpoints;
    private Map<String, Integer> questProgress = new HashMap<>();
    private List<String> activeQuests = new ArrayList<>();
    private long questResetTime;
    public Map<UUID, String> playerGlowColors = new HashMap<>();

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
        this.gpoints = 0;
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
        this.gpoints = 0;
        this.inventoryData = new InventoryData(new ItemStack[storageSize]);
        this.creationDate = creationDate;
    }

    public ClanData(String clanName, String ownerId, List<String> memberIds, int level, double balance,
                    Map<String, Location> bases, boolean pvpWithAllies, Map<String, String> playerRanks,
                    int points, Map<String, List<String>> offlineMessages, InventoryData inventoryData) {
        this.clanName = clanName;
        this.ownerId = ownerId;
        this.memberIds = (memberIds != null) ? new ArrayList<>(memberIds) : new ArrayList<>();
        this.level = level;
        this.balance = balance;
        this.bases = (bases != null) ? new HashMap<>(bases) : new HashMap<>();
        this.pvpWithAllies = pvpWithAllies;
        this.playerRanks = (playerRanks != null) ? new HashMap<>(playerRanks) : new HashMap<>();
        this.points = points;
        this.gpoints = 0;
        this.offlineMessages = (offlineMessages != null) ? new HashMap<>(offlineMessages) : new HashMap<>();
        this.inventoryData = inventoryData;
        this.creationDate = 0L;
        this.glowColor = "NONE";
        this.playerPermissions = new HashMap<>();
    }

    public Map<UUID, String> getPlayerGlowColors() {
        return playerGlowColors;
    }

    public void setPlayerGlowColor(UUID playerUUID, String color) {
        if (color == null) {
            playerGlowColors.remove(playerUUID);
        } else {
            playerGlowColors.put(playerUUID, color.toUpperCase());
        }
    }

    public String getPlayerGlowColor(UUID playerUUID) {
        return playerGlowColors.getOrDefault(playerUUID, null);
    }

    public Map<String, Integer> getQuestProgress() {
        return questProgress;
    }

    public void setQuestProgress(Map<String, Integer> questProgress) {
        this.questProgress = questProgress != null ? questProgress : new HashMap<>();
    }

    public List<String> getActiveQuests() {
        return activeQuests;
    }

    public void setActiveQuests(List<String> activeQuests) {
        this.activeQuests = activeQuests != null ? activeQuests : new ArrayList<>();
    }

    public long getQuestResetTime() {
        return questResetTime;
    }

    public void setQuestResetTime(long questResetTime) {
        this.questResetTime = questResetTime;
    }

    public int getGPoints() {
        return gpoints;
    }

    public void setGPoints(int gpoints) {
        this.gpoints = gpoints;
    }

    public void addGPoints(int amount) {
        this.gpoints += amount;
    }

    public UUID getUniqueId() {
        return uniqueId;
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
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            return;
        }
        this.balance += amount;
    }

    public void setMemberIds(List<String> memberIds) {
        this.memberIds = memberIds;
    }

    public boolean withdrawBalance(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            return false;
        }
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
        return switch (permission) {
            case "deposit", "sethome" -> true;
            default -> false;
        };
    }
}