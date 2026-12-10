package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ClanPointsHandler {

    private final FunnyClans plugin;
    private final ClanManager clanManager;
    private final Map<UUID, Integer> pendingPoints = new ConcurrentHashMap<>();

    public ClanPointsHandler(FunnyClans plugin, ClanManager clanManager) {
        this.plugin = plugin;
        this.clanManager = clanManager;

        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::flushPendingPoints, 40L, 40L);
    }

    public void addPoints(UUID clanId, int points, Player player, String messageKey, String mobName) {
        pendingPoints.merge(clanId, points, Integer::sum);

        if (plugin.getConfigManager().shouldSendPointsMessages() && player != null) {
            if (mobName != null) {
                plugin.sendPrefixedMessage(player, messageKey,
                        "{points}", String.valueOf(points),
                        "{mob}", mobName);
            } else {
                plugin.sendPrefixedMessage(player, messageKey,
                        "{points}", String.valueOf(points));
            }
        }
    }

    public void addPointsForBlockBreak(ClanData clan, Player player) {
        int points = plugin.getConfigManager().getPointsPerBlockBreak();
        if (points <= 0) return;

        addPoints(clan.getUniqueId(), points, player, "points-block-break", null);
    }

    public void addPointsForPlayerKill(ClanData clan, Player killer) {
        int points = plugin.getConfigManager().getPointsPerPlayerKill();
        if (points <= 0) return;

        addPoints(clan.getUniqueId(), points, killer, "points-player-kill", null);
    }

    public void addPointsForMobKill(ClanData clan, EntityType entityType, Player killer) {
        if (clanManager.getMobPointsMap() == null) return;

        String entityName = entityType.name();
        if (clanManager.getMobPointsMap().containsKey(entityName)) {
            int points = clanManager.getMobPointsMap().get(entityName);
            if (points > 0) {
                addPoints(clan.getUniqueId(), points, killer, "clan-points-gained-mob", entityName);
            }
        }
    }

    public void removePendingPoints(UUID clanId) {
        pendingPoints.remove(clanId);
    }

    private void flushPendingPoints() {
        if (pendingPoints.isEmpty()) return;

        Map<UUID, Integer> toFlush = new ConcurrentHashMap<>(pendingPoints);
        pendingPoints.clear();

        for (Map.Entry<UUID, Integer> entry : toFlush.entrySet()) {
            ClanData clan = clanManager.getClanById(entry.getKey());
            if (clan != null && clanManager.getClan(clan.getClanName()) != null) {
                int points = entry.getValue();
                clan.addPoints(points);
                plugin.getDatabaseManager().saveClan(clan);
                clanManager.checkAndUpgradeClan(clan);
            }
        }
    }

}