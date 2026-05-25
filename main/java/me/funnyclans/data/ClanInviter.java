package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import me.funnyclans.utils.ColorUtils;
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

    public boolean invitePlayer(Player inviter, ClanData clan, String invitedPlayerId) {
        UUID invitedUUID = UUID.fromString(invitedPlayerId);

        if (clanManager.getPlayerInvitations().containsKey(invitedUUID)) {
            String invitedName = Bukkit.getOfflinePlayer(invitedUUID).getName();
            if (invitedName == null) invitedName = "Неизвестный игрок";
            plugin.sendPrefixedErrorMessage(inviter, "clan-invite-already-invited", "{player}", invitedName);
            return false;
        }

        if (clanManager.isPlayerInClan(invitedPlayerId)) {
            String invitedName = Bukkit.getOfflinePlayer(invitedUUID).getName();
            if (invitedName == null) invitedName = "Неизвестный игрок";
            plugin.sendPrefixedErrorMessage(inviter, "clan-invite-already-in-clan", "{player}", invitedName);
            return false;
        }

        int maxMembers = plugin.getConfigManager().getMaxClanMembers(clan.getLevel());
        if (clan.getMemberIds().size() >= maxMembers) {
            plugin.sendPrefixedErrorMessage(inviter, "clan-max-members-reached", "{max_members}", String.valueOf(maxMembers));
            return false;
        }

        if (inviter.getUniqueId().equals(invitedUUID)) {
            plugin.sendPrefixedErrorMessage(inviter, "clan-invite-self");
            return false;
        }

        clanManager.getPlayerInvitations().put(invitedUUID, clan.getClanName());

        Player invitedPlayer = Bukkit.getPlayer(invitedUUID);
        if (invitedPlayer != null) {
            plugin.sendPrefixedMessage(invitedPlayer, "clan-invite-success-receiver",
                    "{player}", inviter.getName(), "{clan}", clan.getClanName());
        }

        plugin.sendPrefixedMessage(inviter, "clan-invite-success-sender",
                "{player}", Bukkit.getOfflinePlayer(invitedUUID).getName(), "{clan}", clan.getClanName());
        return true;
    }

    public boolean acceptInvite(Player player, String clanName) {
        UUID playerId = player.getUniqueId();
        String invitedClanName = clanManager.getPlayerInvitations().get(playerId);

        if (invitedClanName == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-accept-no-invitation");
            return false;
        }

        String cleanClanName = stripColorCodes(clanName);
        String cleanInvitedClanName = stripColorCodes(invitedClanName);

        if (!cleanInvitedClanName.equalsIgnoreCase(cleanClanName)) {
            plugin.sendPrefixedErrorMessage(player, "clan-accept-no-invitation");
            return false;
        }

        ClanData clan = clanManager.getClan(invitedClanName);
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-not-found");
            clanManager.getPlayerInvitations().remove(playerId);
            return false;
        }

        int maxMembers = plugin.getConfigManager().getMaxClanMembers(clan.getLevel());
        if (clan.getMemberIds().size() >= maxMembers) {
            plugin.sendPrefixedErrorMessage(player, "clan-max-members-reached", "{max_members}", String.valueOf(maxMembers));
            clanManager.getPlayerInvitations().remove(playerId);
            return false;
        }

        if (clan.addMember(playerId.toString())) {
            clanManager.getPlayerClanMap().put(playerId.toString(), clan.getClanName());
            plugin.getDatabaseManager().saveClan(clan);
            clanManager.getPlayerInvitations().remove(playerId);
            plugin.sendPrefixedMessage(player, "clan-accept-success");
            broadcastToClanMembers(clan, "player-joined-clan",
                    "{player}", player.getName(), "{clan}", clan.getClanName());
            return true;
        } else {
            plugin.sendPrefixedErrorMessage(player, "clan-max-members-reached", "{max_members}", String.valueOf(maxMembers));
            return false;
        }
    }

    public boolean declineInvite(Player player, String clanName) {
        UUID playerId = player.getUniqueId();
        String invitedClanName = clanManager.getPlayerInvitations().get(playerId);

        if (invitedClanName == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-accept-no-invitation");
            return false;
        }

        String cleanClanName = stripColorCodes(clanName);
        String cleanInvitedClanName = stripColorCodes(invitedClanName);

        if (!cleanInvitedClanName.equalsIgnoreCase(cleanClanName)) {
            plugin.sendPrefixedErrorMessage(player, "clan-accept-no-invitation");
            return false;
        }

        clanManager.getPlayerInvitations().remove(playerId);
        plugin.sendPrefixedMessage(player, "clan-invite-declined");
        return true;
    }

    public void sendInviteMessage(Player invitedPlayer, String clanName, String inviterName) {
        plugin.sendPrefixedMessage(invitedPlayer, "clan-invite-success-receiver",
                "{player}", inviterName,
                "{clan}", clanName);

        net.md_5.bungee.api.chat.TextComponent acceptBtn = new net.md_5.bungee.api.chat.TextComponent(
                net.md_5.bungee.api.chat.TextComponent.fromLegacyText(ColorUtils.colorize("          &a[ДА]"))
        );
        acceptBtn.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(
                net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/clan accept " + clanName
        ));
        acceptBtn.setHoverEvent(new net.md_5.bungee.api.chat.HoverEvent(
                net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT,
                new net.md_5.bungee.api.chat.ComponentBuilder(ColorUtils.colorize("&aПринять приглашение в клан " + clanName)).create()
        ));

        net.md_5.bungee.api.chat.TextComponent space = new net.md_5.bungee.api.chat.TextComponent(" ");

        net.md_5.bungee.api.chat.TextComponent declineBtn = new net.md_5.bungee.api.chat.TextComponent(
                net.md_5.bungee.api.chat.TextComponent.fromLegacyText(ColorUtils.colorize("&c[НЕТ]"))
        );
        declineBtn.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(
                net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/clan accept " + clanName + " отклонить"
        ));
        declineBtn.setHoverEvent(new net.md_5.bungee.api.chat.HoverEvent(
                net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT,
                new net.md_5.bungee.api.chat.ComponentBuilder(ColorUtils.colorize("&cОтклонить приглашение в клан " + clanName)).create()
        ));

        invitedPlayer.spigot().sendMessage(acceptBtn, space, declineBtn);
    }

    private void broadcastToClanMembers(ClanData clan, String messageKey, String... replacements) {
        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null) {
                plugin.sendPrefixedMessage(member, messageKey, replacements);
            }
        }
    }

    private String stripColorCodes(String text) {
        if (text == null) return "";
        return text.replaceAll("[&§][0-9a-fk-or]", "").trim();
    }
}