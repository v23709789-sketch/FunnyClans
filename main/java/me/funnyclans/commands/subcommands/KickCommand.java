package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class KickCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.kick")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "kick")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length == 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-kick-no-player-specified");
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

        if (!clan.isMember(targetPlayerUUID)) {
            plugin.sendPrefixedErrorMessage(player, "clan-kick-not-member",
                    "{player}", targetPlayerName);
            return;
        }

        if (clan.getOwnerId().equals(targetPlayerUUID)) {
            plugin.sendPrefixedErrorMessage(player, "clan-kick-owner");
            return;
        }

        if (targetPlayerUUID.equals(player.getUniqueId().toString())) {
            plugin.sendPrefixedErrorMessage(player, "clan-kick-self");
            return;
        }

        UUID targetUUID = targetPlayer.getUniqueId();

        plugin.getGlowManager().handlePlayerKickedFromClan(clan, targetUUID);

        clan.getMemberIds().remove(targetUUID.toString());
        clan.getPlayerRanks().remove(targetUUID.toString());
        plugin.getClanManager().getPlayerClanMap().remove(targetUUID.toString());
        plugin.getDatabaseManager().saveClan(clan);
        plugin.sendPrefixedMessage(player, "clan-kick-success",
                "{player}", targetPlayerName);
        plugin.sendPrefixedMessage(targetPlayer, "clan-kick-kicked",
                "{clan}", clan.getClanName());

        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null && member.isOnline() && !member.equals(player)) {
                plugin.sendPrefixedMessage(member, "clan-kick-broadcast",
                        "{player}", targetPlayerName,
                        "{kicker}", player.getName());
            }
        }

        String glowColor = clan.getGlowColor();
        if (glowColor != null && !glowColor.equalsIgnoreCase("NONE")) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                plugin.getGlowManager().applyGlowToClan(clan);
            }, 2L);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.getGlowManager().clearGlowCacheForPlayer(targetUUID);
        }, 3L);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length == 1) {
            ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
            if (clan == null) {
                return new ArrayList<>();
            }

            String currentArg = args[0].toLowerCase();
            List<String> suggestions = new ArrayList<>();
            String playerUUID = player.getUniqueId().toString();

            for (String memberId : clan.getMemberIds()) {
                if (memberId.equals(clan.getOwnerId())) {
                    continue;
                }

                if (memberId.equals(playerUUID)) {
                    continue;
                }

                Player member = Bukkit.getPlayer(UUID.fromString(memberId));
                if (member != null) {
                    String memberName = member.getName();
                    if (memberName.toLowerCase().startsWith(currentArg)) {
                        suggestions.add(memberName);
                    }
                } else {
                    String offlineName = Bukkit.getOfflinePlayer(UUID.fromString(memberId)).getName();
                    if (offlineName != null && offlineName.toLowerCase().startsWith(currentArg)) {
                        suggestions.add(offlineName);
                    }
                }
            }

            return suggestions;
        }

        return new ArrayList<>();
    }

    @Override
    public String getSubCommandName() {
        return "kick";
    }
}