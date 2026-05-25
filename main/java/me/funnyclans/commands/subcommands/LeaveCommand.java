package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LeaveCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.leave")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (clan.getOwnerId().equals(player.getUniqueId().toString())) {
            plugin.sendPrefixedErrorMessage(player, "clan-leave-owner");
            return;
        }

        UUID playerUUID = player.getUniqueId();

        plugin.getGlowManager().handlePlayerKickedFromClan(clan, playerUUID);

        List<String> memberIds = new ArrayList<>(clan.getMemberIds());
        boolean removed = memberIds.remove(playerUUID.toString());

        if (removed) {
            clan.setMemberIds(memberIds);
            clan.getPlayerRanks().remove(playerUUID.toString());
            plugin.getClanManager().getPlayerClanMap().remove(playerUUID.toString());
            plugin.getDatabaseManager().saveClan(clan);

            plugin.sendPrefixedMessage(player, "clan-leave-success");

            for (String memberId : clan.getMemberIds()) {
                Player member = Bukkit.getPlayer(UUID.fromString(memberId));
                if (member != null && member.isOnline()) {
                    plugin.sendPrefixedMessage(member, "player-left-clan",
                            "{player}", player.getName(),
                            "{clan}", clan.getClanName());
                }
            }

            String glowColor = clan.getGlowColor();
            if (glowColor != null && !glowColor.equalsIgnoreCase("NONE")) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    plugin.getGlowManager().applyGlowToClan(clan);
                }, 2L);
            }

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                plugin.getGlowManager().clearGlowCacheForPlayer(playerUUID);
            }, 3L);

        } else {
            plugin.sendPrefixedErrorMessage(player, "clan-leave-failed");
        }
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return new ArrayList<>();
    }

    @Override
    public String getSubCommandName() {
        return "leave";
    }
}