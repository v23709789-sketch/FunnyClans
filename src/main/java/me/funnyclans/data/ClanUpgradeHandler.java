package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ClanUpgradeHandler {

    private final FunnyClans plugin;
    public final ClanManager clanManager;

    public ClanUpgradeHandler(FunnyClans plugin, ClanManager clanManager) {
        this.plugin = plugin;
        this.clanManager = clanManager;
    }

    public void checkAndUpgradeClan(ClanData clan) {
        int currentLevel = clan.getLevel();
        int maxLevel = plugin.getConfigManager().getMaxClanLevel();

        if (currentLevel >= maxLevel) {
            return;
        }

        int requiredPoints = plugin.getConfigManager().getUpgradePoints(currentLevel);
        int clanPoints = clan.getPoints();

        if (clanPoints >= requiredPoints) {
            clan.setPoints(clanPoints - requiredPoints);
            int newLevel = currentLevel + 1;
            clan.setLevel(newLevel);
            plugin.getDatabaseManager().saveClan(clan);

            int maxMembers = plugin.getConfigManager().getMaxClanMembers(newLevel);
            int balanceLimit = plugin.getConfigManager().getMaxBalanceCapacity(newLevel);
            int maxBases = plugin.getConfigManager().getMaxBases(newLevel);
            int storageSlots = plugin.getConfigManager().getStorageSlots(newLevel);

            for (String memberId : clan.getMemberIds()) {
                Player member = Bukkit.getPlayer(UUID.fromString(memberId));
                if (member != null && member.isOnline()) {
                    plugin.sendMultilineMessage(member, "clan-level-upgraded",
                            "{level}", String.valueOf(newLevel),
                            "{cost}", String.valueOf(requiredPoints),
                            "{max_members}", String.valueOf(maxMembers),
                            "{balance_limit}", String.valueOf(balanceLimit),
                            "{max_bases}", String.valueOf(maxBases),
                            "{storage_slots}", String.valueOf(storageSlots));
                }
            }

            checkAndUpgradeClan(clan);
        }
    }
}