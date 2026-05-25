package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.entity.Player;

public class ClanEconomy {

    private final FunnyClans plugin;
    private final ClanManager clanManager;

    public ClanEconomy(FunnyClans plugin, ClanManager clanManager) {
        this.plugin = plugin;
        this.clanManager = clanManager;
    }

    public boolean investClanMoney(Player player, String clanName, double amount) {
        ClanData clan = clanManager.getClan(clanName);
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-not-found", "{clan}", clanName);
            return false;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "deposit")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return false;
        }

        int currentClanLevel = clan.getLevel();
        int maxCapacity = plugin.getConfigManager().getMaxBalanceCapacity(currentClanLevel);

        if (clan.getBalance() + amount > maxCapacity) {
            plugin.sendPrefixedErrorMessage(player, "clan-invest-max-capacity-exceeded",
                    "{balance}", String.format("%.2f", clan.getBalance()),
                    "{amount}", String.format("%.2f", amount),
                    "{max_capacity}", String.valueOf(maxCapacity));
            return false;
        }

        if (amount <= 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-invest-zero-amount");
            return false;
        }

        if (plugin.getEconomyManager().getBalance(player.getUniqueId()) < amount) {
            plugin.sendPrefixedErrorMessage(player, "clan-invest-not-enough-money");
            return false;
        }

        if (!plugin.getEconomyManager().withdrawMoney(player.getUniqueId(), amount)) {
            plugin.sendPrefixedErrorMessage(player, "clan-invest-not-enough-money");
            return false;
        }

        clan.addBalance(amount);
        plugin.getDatabaseManager().saveClan(clan);
        plugin.sendPrefixedMessage(player, "clan-deposit-success",
                "{amount}", String.valueOf(amount), "{clan}", clanName);
        return true;
    }

    public boolean withdrawClanMoney(Player player, String clanName, double amount) {
        ClanData clan = clanManager.getClan(clanName);
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-not-found");
            return false;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "withdraw")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return false;
        }

        if (amount <= 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-withdraw-zero-amount");
            return false;
        }

        if (clan.getBalance() < amount) {
            plugin.sendPrefixedErrorMessage(player, "clan-withdraw-not-enough-money");
            return false;
        }

        if (!clan.withdrawBalance(amount)) {
            plugin.sendPrefixedErrorMessage(player, "clan-withdraw-not-enough-money");
            return false;
        }

        if (!plugin.getEconomyManager().addMoney(player.getUniqueId(), amount)) {
            clan.addBalance(amount);
            plugin.getDatabaseManager().saveClan(clan);
            plugin.sendPrefixedErrorMessage(player, "Failed to add money to your account.");
            return false;
        }

        plugin.getDatabaseManager().saveClan(clan);
        plugin.sendPrefixedMessage(player, "clan-withdraw-success",
                "{clan}", clanName,
                "{amount}", String.format("%.2f", amount),
                "{currency}", plugin.getConfigManager().getCurrencyName());
        return true;
    }
}