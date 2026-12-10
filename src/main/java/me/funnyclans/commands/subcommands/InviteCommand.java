package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

public class InviteCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.invite")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "invite")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length == 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-invite-invalid-args");
            return;
        }

        String targetPlayerName = args[0];
        Player targetPlayer = Bukkit.getPlayer(targetPlayerName);

        if (targetPlayer == null) {
            plugin.sendPrefixedErrorMessage(player, "player-not-found",
                    "{player}", targetPlayerName);
            return;
        }

        String targetPlayerUUID = targetPlayer.getUniqueId().toString();

        if (clan.isMember(targetPlayerUUID)) {
            plugin.sendPrefixedErrorMessage(player, "clan-invite-already-in-clan",
                    "{player}", targetPlayerName);
            return;
        }

        if (clan.getOwnerId().equals(targetPlayerUUID)) {
            plugin.sendPrefixedErrorMessage(player, "clan-invite-self");
            return;
        }
        if (targetPlayerUUID.equals(player.getUniqueId().toString())) {
            plugin.sendPrefixedErrorMessage(player, "clan-invite-self");
            return;
        }

        plugin.getClanManager().invitePlayer(player, clan, targetPlayerUUID);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return null;
    }

    @Override
    public String getSubCommandName() {
        return "invite";
    }
}