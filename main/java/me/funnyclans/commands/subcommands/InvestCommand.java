package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.economy.VaultEconomyManager;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Collections;

public class InvestCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "not-in-a-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "deposit")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length == 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-invest-no-amount-specified");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(args[0]);
        } catch (NumberFormatException e) {
            plugin.sendPrefixedErrorMessage(player, "clan-invest-invalid-amount",
                    "{amount}", args[0]);
            return;
        }

        if (amount <= 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-invest-amount-too-small");
            return;
        }

        VaultEconomyManager economyManager = plugin.getEconomyManager();
        if (economyManager == null) {
            plugin.getLogger().severe("EconomyManager is null! Check if Vault is properly setup.");
            plugin.sendPrefixedErrorMessage(player, "economy-not-found");
            return;
        }

        if (!economyManager.hasEnough(player, amount)) {
            plugin.sendPrefixedErrorMessage(player, "not-enough-money",
                    "{cost}", String.valueOf(amount));
            return;
        }

        double balanceLimit = plugin.getConfigManager().getMaxBalanceCapacity(clan.getLevel());

        if (clan.getBalance() + amount > balanceLimit) {
            plugin.sendPrefixedErrorMessage(player, "clan-invest-limit-reached",
                    "{limit}", String.valueOf(balanceLimit));
            return;
        }

        economyManager.withdraw(player, amount);
        clan.addBalance(amount);
        plugin.getDatabaseManager().saveClan(clan);

        plugin.sendPrefixedMessage(player, "clan-invest-success",
                "{amount}", String.valueOf(amount),
                "{balance}", String.valueOf(clan.getBalance()));
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getSubCommandName() {
        return "invest";
    }
}