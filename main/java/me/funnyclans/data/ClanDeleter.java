package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ClanDeleter {

    private final FunnyClans plugin;
    private final ClanManager clanManager;

    public ClanDeleter(FunnyClans plugin, ClanManager clanManager) {
        this.plugin = plugin;
        this.clanManager = clanManager;
    }

    public boolean deleteClan(String clanName) {
        ClanData clan = clanManager.getClan(clanName);
        if (clan == null) {
            return false;
        }

        plugin.getGlowManager().clearAllCachesForClan(clan);

        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null && member.isOnline()) {
                for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                    plugin.getGlowManager().sendRealArmorPacket(onlinePlayer, member);
                }
            }
        }

        clanManager.removeClanFromMemory(clan);
        plugin.getDatabaseManager().deleteClan(clanName);
        return true;
    }

    public void initiateClanDeletion(Player player, ClanData clan) {
        if (clanManager.getClansWaitingForDeletion().containsKey(player.getUniqueId())) {
            plugin.sendPrefixedErrorMessage(player, "clan-delete-already-initiated");
            return;
        }

        clanManager.getClansWaitingForDeletion().put(player.getUniqueId(), clan.getClanName());
        plugin.sendPrefixedMessage(player, "clan-delete-confirm-required");
        broadcastToClanMembers(clan, "clan-deletion-initiated", "{player}", player.getName());
    }

    public boolean confirmClanDeletion(Player player) {
        String clanName = clanManager.getClansWaitingForDeletion().get(player.getUniqueId());
        if (clanName == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-delete-no-confirmation");
            return false;
        }

        ClanData clan = clanManager.getClan(clanName);
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-not-found");
            clanManager.getClansWaitingForDeletion().remove(player.getUniqueId());
            return false;
        }

        if (!clan.getOwnerId().equals(player.getUniqueId().toString())) {
            plugin.sendPrefixedErrorMessage(player, "clan-delete-permission-denied");
            return false;
        }

        boolean success = deleteClan(clanName);
        if (success) {
            plugin.sendPrefixedMessage(player, "clan-delete-success");
            broadcastToClanMembers(clan, "clan-deleted", "{clan}", clanName);
        } else {
            plugin.sendPrefixedErrorMessage(player, "clan-not-found");
        }

        clanManager.getClansWaitingForDeletion().remove(player.getUniqueId());
        return success;
    }

    public void cancelClanDeletion(Player player) {
        String clanName = clanManager.getClansWaitingForDeletion().remove(player.getUniqueId());
        if (clanName != null) {
            plugin.sendPrefixedMessage(player, "clan-delete-cancelled");
            ClanData clan = clanManager.getClan(clanName);
            if (clan != null) {
                broadcastToClanMembers(clan, "clan-deletion-cancelled", "{player}", player.getName());
            }
        } else {
            plugin.sendPrefixedErrorMessage(player, "clan-delete-no-confirmation");
        }
    }

    private void broadcastToClanMembers(ClanData clan, String messageKey, String... replacements) {
        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null) {
                plugin.sendPrefixedMessage(member, messageKey, replacements);
            }
        }
    }
}