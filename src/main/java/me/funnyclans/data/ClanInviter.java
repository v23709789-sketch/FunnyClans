package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ClanInviter {

    private final FunnyClans plugin;
    private final ClanManager clanManager;

    public ClanInviter(FunnyClans plugin, ClanManager clanManager) {
        this.plugin = plugin;
        this.clanManager = clanManager;
    }

    public void invitePlayer(Player inviter, ClanData clan, String invitedPlayerId) {
        UUID invitedUUID = UUID.fromString(invitedPlayerId);

        if (clanManager.getPlayerInvitations().containsKey(invitedUUID)) {
            String invitedName = Bukkit.getOfflinePlayer(invitedUUID).getName();
            if (invitedName == null) invitedName = "Неизвестный игрок";
            plugin.sendPrefixedErrorMessage(inviter, "clan-invite-already-invited", "{player}", invitedName);
            return;
        }

        if (clanManager.isPlayerInClan(invitedPlayerId)) {
            String invitedName = Bukkit.getOfflinePlayer(invitedUUID).getName();
            if (invitedName == null) invitedName = "Неизвестный игрок";
            plugin.sendPrefixedErrorMessage(inviter, "clan-invite-already-in-clan", "{player}", invitedName);
            return;
        }

        int maxMembers = plugin.getConfigManager().getMaxClanMembers(clan.getLevel());
        if (clan.getMemberIds().size() >= maxMembers) {
            plugin.sendPrefixedErrorMessage(inviter, "clan-max-members-reached", "{max_members}", String.valueOf(maxMembers));
            return;
        }

        if (inviter.getUniqueId().equals(invitedUUID)) {
            plugin.sendPrefixedErrorMessage(inviter, "clan-invite-self");
            return;
        }

        clanManager.getPlayerInvitations().put(invitedUUID, clan.getClanName());

        Player invitedPlayer = Bukkit.getPlayer(invitedUUID);
        if (invitedPlayer != null) {
            plugin.sendPrefixedMessage(invitedPlayer, "clan-invite-success-receiver",
                    "{player}", inviter.getName(), "{clan}", clan.getClanName());
        }

        plugin.sendPrefixedMessage(inviter, "clan-invite-success-sender",
                "{player}", Bukkit.getOfflinePlayer(invitedUUID).getName(), "{clan}", clan.getClanName());
    }

    public void acceptInvite(Player player, String clanName) {
        UUID playerId = player.getUniqueId();
        String invitedClanName = clanManager.getPlayerInvitations().get(playerId);

        if (invitedClanName == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-accept-no-invitation");
            return;
        }

        String cleanClanName = stripColorCodes(clanName);
        String cleanInvitedClanName = stripColorCodes(invitedClanName);

        if (!cleanInvitedClanName.equalsIgnoreCase(cleanClanName)) {
            plugin.sendPrefixedErrorMessage(player, "clan-accept-no-invitation");
            return;
        }

        ClanData clan = clanManager.getClan(invitedClanName);
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-not-found");
            clanManager.getPlayerInvitations().remove(playerId);
            return;
        }

        int maxMembers = plugin.getConfigManager().getMaxClanMembers(clan.getLevel());
        if (clan.getMemberIds().size() >= maxMembers) {
            plugin.sendPrefixedErrorMessage(player, "clan-max-members-reached", "{max_members}", String.valueOf(maxMembers));
            clanManager.getPlayerInvitations().remove(playerId);
            return;
        }

        if (clan.addMember(playerId.toString())) {
            clanManager.getPlayerClanMap().put(playerId.toString(), clan.getClanName());
            plugin.getDatabaseManager().saveClan(clan);
            clanManager.getPlayerInvitations().remove(playerId);
            plugin.sendPrefixedMessage(player, "clan-accept-success");
            broadcastToClanMembers(clan,
                    "{player}", player.getName(), "{clan}", clan.getClanName());
        } else {
            plugin.sendPrefixedErrorMessage(player, "clan-max-members-reached", "{max_members}", String.valueOf(maxMembers));
        }
    }

    public void declineInvite(Player player, String clanName) {
        UUID playerId = player.getUniqueId();
        String invitedClanName = clanManager.getPlayerInvitations().get(playerId);

        if (invitedClanName == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-accept-no-invitation");
            return;
        }

        String cleanClanName = stripColorCodes(clanName);
        String cleanInvitedClanName = stripColorCodes(invitedClanName);

        if (!cleanInvitedClanName.equalsIgnoreCase(cleanClanName)) {
            plugin.sendPrefixedErrorMessage(player, "clan-accept-no-invitation");
            return;
        }

        clanManager.getPlayerInvitations().remove(playerId);
        plugin.sendPrefixedMessage(player, "clan-invite-declined");
    }

    private void broadcastToClanMembers(ClanData clan, String... replacements) {
        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null) {
                plugin.sendPrefixedMessage(member, "player-joined-clan", replacements);
            }
        }
    }

    private String stripColorCodes(String text) {
        if (text == null) return "";
        return text.replaceAll("[&§][0-9a-fk-or]", "").trim();
    }
}