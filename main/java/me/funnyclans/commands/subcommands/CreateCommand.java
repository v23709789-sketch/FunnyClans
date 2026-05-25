package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.economy.VaultEconomyManager;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CreateCommand implements SubCommand {

    public FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.create")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length == 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-create-invalid-name-length",
                    "{clan}", "",
                    "{max_length}", String.valueOf(plugin.getConfigManager().getMaxClanNameLength()));
            return;
        }

        String clanName = ColorUtils.colorize(String.join(" ", args));

        String strippedClanName = ColorUtils.stripColor(clanName);
        if (strippedClanName.isEmpty()) {
            plugin.sendPrefixedErrorMessage(player, "clan-create-invalid-name-symbols",
                    "{clan}", clanName);
            return;
        }

        if (!strippedClanName.matches("[a-zA-Z0-9_]+")) {
            plugin.sendPrefixedErrorMessage(player, "clan-create-invalid-name-symbols",
                    "{clan}", clanName);
            return;
        }

        double creationCost = plugin.getConfigManager().getClanCreationCost();

        VaultEconomyManager economyManager = (VaultEconomyManager) plugin.getEconomyManager();

        if (economyManager == null) {
            plugin.getLogger().severe("EconomyManager is null! Check if Vault is properly setup.");
            plugin.sendPrefixedErrorMessage(player, "economy-not-found");
            return;
        }

        if (creationCost > 0 && !economyManager.hasEnough(player, creationCost)) {
            plugin.sendPrefixedErrorMessage(player, "not-enough-money",
                    "{cost}", String.valueOf(creationCost));
            return;
        }

        boolean createResult = plugin.getClanManager().createClan(player, clanName);

        if (createResult && creationCost > 0) {
            economyManager.withdraw(player, creationCost);
        }

    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("<название клана>");
        }
        return new ArrayList<>();
    }

    @Override
    public String getSubCommandName() {
        return "create";
    }
}