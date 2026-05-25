package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class ClanPointsHandler {

    private final FunnyClans plugin;
    private final ClanManager clanManager;

    public ClanPointsHandler(FunnyClans plugin, ClanManager clanManager) {
        this.plugin = plugin;
        this.clanManager = clanManager;
    }

    public void addPointsForMobKill(ClanData clan, EntityType entityType, Player killer) {
        if (clanManager.getMobPointsMap() == null) {
            plugin.getLogger().severe("mobPointsMap is null in addPointsForMobKill. Mob points will not be awarded.");
            return;
        }

        String entityName = entityType.name();
        if (clanManager.getMobPointsMap().containsKey(entityName)) {
            int pointsGained = clanManager.getMobPointsMap().get(entityName);
            if (pointsGained > 0) {
                clan.addPoints(pointsGained);
                plugin.getDatabaseManager().saveClan(clan);
                if (plugin.getConfigManager().shouldSendPointsMessages() && killer != null) {
                    plugin.sendPrefixedMessage(killer, "clan-points-gained-mob",
                            "{points}", String.valueOf(pointsGained),
                            "{mob}", entityName);
                }
                clanManager.checkAndUpgradeClan(clan);
            }
        }
    }
}