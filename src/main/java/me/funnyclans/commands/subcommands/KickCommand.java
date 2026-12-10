package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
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
        String targetPlayerUUID = findMemberUUIDByName(clan, targetPlayerName);

        if (targetPlayerUUID == null) {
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

        UUID targetUUID = UUID.fromString(targetPlayerUUID);

        plugin.getGlowManager().handlePlayerKickedFromClan(clan, targetUUID);

        clan.getMemberIds().remove(targetPlayerUUID);
        clan.getPlayerRanks().remove(targetPlayerUUID);
        clan.getPlayerPermissions().remove(targetPlayerUUID);
        clan.getPlayerGlowColors().remove(targetUUID);
        plugin.getClanManager().getPlayerClanMap().remove(targetPlayerUUID);
        plugin.getDatabaseManager().saveClan(clan);

        String displayName = getDisplayName(targetUUID, targetPlayerName);

        plugin.sendPrefixedMessage(player, "clan-kick-success",
                "{player}", displayName);

        Player onlineTarget = Bukkit.getPlayer(targetUUID);
        if (onlineTarget != null && onlineTarget.isOnline()) {
            plugin.sendPrefixedMessage(onlineTarget, "clan-kick-kicked",
                    "{clan}", clan.getClanName());
        }

        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null && member.isOnline() && !member.equals(player)) {
                plugin.sendPrefixedMessage(member, "clan-kick-broadcast",
                        "{player}", displayName,
                        "{kicker}", player.getName());
            }
        }

        String glowColor = clan.getGlowColor();
        if (glowColor != null && !glowColor.equalsIgnoreCase("NONE")) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.getGlowManager().applyGlowToClan(clan), 2L);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.getGlowManager().clearGlowCacheForPlayer(targetUUID), 3L);
    }

    private String findMemberUUIDByName(ClanData clan, String name) {
        for (String memberId : clan.getMemberIds()) {
            try {
                UUID uuid = UUID.fromString(memberId);
                Player online = Bukkit.getPlayer(uuid);
                if (online != null && online.getName().equalsIgnoreCase(name)) {
                    return memberId;
                }
                OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
                if (offline.getName() != null && offline.getName().equalsIgnoreCase(name)) {
                    return memberId;
                }
            } catch (IllegalArgumentException ignored) {}
        }
        return null;
    }

    private String getDisplayName(UUID uuid, String fallback) {
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            return online.getName();
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
        if (offline.getName() != null) {
            return offline.getName();
        }
        return fallback;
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
                if (memberId.equals(clan.getOwnerId())) continue;
                if (memberId.equals(playerUUID)) continue;

                try {
                    UUID uuid = UUID.fromString(memberId);
                    Player member = Bukkit.getPlayer(uuid);
                    String memberName;

                    if (member != null) {
                        memberName = member.getName();
                    } else {
                        OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
                        memberName = offline.getName();
                    }

                    if (memberName != null && memberName.toLowerCase().startsWith(currentArg)) {
                        suggestions.add(memberName);
                    }
                } catch (IllegalArgumentException ignored) {}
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