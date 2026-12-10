package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.entity.Player;

public class ClanCreator {

    private final FunnyClans plugin;
    private final ClanManager clanManager;

    public ClanCreator(FunnyClans plugin, ClanManager clanManager) {
        this.plugin = plugin;
        this.clanManager = clanManager;
    }

    public boolean createClan(Player player, String clanName) {
        if (clanName == null || clanName.isEmpty() || clanName.length() > plugin.getConfigManager().getMaxClanNameLength()) {
            plugin.sendPrefixedErrorMessage(player, "clan-create-invalid-name-length",
                    "{clan}", clanName,
                    "{max_length}", String.valueOf(plugin.getConfigManager().getMaxClanNameLength()));
            return false;
        }

        if (clanManager.getClans().containsKey(clanName.toLowerCase())) {
            plugin.sendPrefixedErrorMessage(player, "clan-create-already-exists",
                    "{clan}", clanName);
            return false;
        }

        if (clanManager.getPlayerClanMap().containsKey(player.getUniqueId().toString())) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return false;
        }

        int storageSize = plugin.getConfigManager().getStorageSize();
        ClanData newClan = new ClanData(clanName, player.getUniqueId().toString(), System.currentTimeMillis(), storageSize);

        clanManager.addClanToMemory(newClan);
        plugin.getDatabaseManager().saveClan(newClan);

        double creationCost = plugin.getConfigManager().getClanCreationCost();
        if (creationCost > 0) {
            plugin.sendPrefixedMessage(player, "clan-create-success-with-cost",
                    "{clan}", clanName,
                    "{cost}", String.valueOf(creationCost),
                    "{currency}", plugin.getConfigManager().getCurrencyName());
        } else {
            plugin.sendPrefixedMessage(player, "clan-create-success",
                    "{clan}", clanName);
        }
        return true;
    }
}