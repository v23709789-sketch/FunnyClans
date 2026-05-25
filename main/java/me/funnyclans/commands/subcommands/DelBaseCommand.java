package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.entity.Player;

import java.util.List;

public class DelBaseCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.delbase")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length != 1) {
            plugin.sendPrefixedErrorMessage(player, "invalid-argument");
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "sethome")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        String baseName = args[0].toLowerCase();
        if (clan.removeBase(baseName)) {
            plugin.getDatabaseManager().saveClan(clan);
            plugin.sendPrefixedMessage(player, "clan-base-delete-success",
                    "{base}", baseName,
                    "{clan}", clan.getClanName());
        } else {
            plugin.sendPrefixedErrorMessage(player, "clan-base-delete-not-found",
                    "{base}", baseName,
                    "{clan}", clan.getClanName());
        }
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return null;
    }

    @Override
    public String getSubCommandName() {
        return "delbase";
    }
}