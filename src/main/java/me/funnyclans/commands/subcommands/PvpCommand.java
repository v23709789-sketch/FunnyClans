package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.entity.Player;

import java.util.List;

public class PvpCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "not-in-a-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "pvp")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (clan.isPvpWithAllies()) {
            clan.setPvpWithAllies(false);
            plugin.getDatabaseManager().saveClan(clan);
            plugin.sendPrefixedMessage(player, "clan-pvp-disabled",
                    "{clan}", clan.getClanName());
        } else {
            clan.setPvpWithAllies(true);
            plugin.getDatabaseManager().saveClan(clan);
            plugin.sendPrefixedMessage(player, "clan-pvp-enabled",
                    "{clan}", clan.getClanName());
        }
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return null;
    }

    @Override
    public String getSubCommandName() {
        return "pvp";
    }
}