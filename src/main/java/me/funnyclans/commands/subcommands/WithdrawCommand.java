package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.economy.VaultEconomyManager;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Collections;

public class WithdrawCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "not-in-a-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "withdraw")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length == 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-withdraw-no-amount-specified");
            return;
        }

        if (!args[0].matches("\\d+(\\.\\d+)?")) {
            plugin.sendPrefixedErrorMessage(player, "clan-withdraw-invalid-amount",
                    "{amount}", args[0]);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(args[0]);
        } catch (NumberFormatException e) {
            plugin.sendPrefixedErrorMessage(player, "clan-withdraw-invalid-amount",
                    "{amount}", args[0]);
            return;
        }

        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-withdraw-invalid-amount",
                    "{amount}", args[0]);
            return;
        }

        if (clan.getBalance() < amount) {
            plugin.sendPrefixedErrorMessage(player, "clan-withdraw-not-enough-funds");
            return;
        }

        VaultEconomyManager economyManager = plugin.getEconomyManager();
        if (economyManager == null) {
            plugin.getLogger().severe("EconomyManager is null! Check if Vault is properly setup.");
            plugin.sendPrefixedErrorMessage(player, "economy-not-found");
            return;
        }

        clan.withdrawBalance(amount);
        economyManager.addMoney(player.getUniqueId(), amount);
        plugin.getDatabaseManager().saveClan(clan);

        plugin.sendPrefixedMessage(player, "clan-withdraw-success",
                "{amount}", String.valueOf(amount),
                "{player_balance}", String.valueOf(economyManager.getBalance(player.getUniqueId())),
                "{clan_balance}", String.valueOf(clan.getBalance()));
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getSubCommandName() {
        return "withdraw";
    }
}