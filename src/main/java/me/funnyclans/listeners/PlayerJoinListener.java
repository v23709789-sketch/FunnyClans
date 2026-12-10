package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.UUID;

public class PlayerJoinListener implements Listener {

    private final FunnyClans plugin;

    public PlayerJoinListener(FunnyClans plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoinEvent(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();
        String playerIdStr = playerId.toString();

        if (plugin.getClanManager().isPlayerInClan(playerIdStr)) {
            ClanData clan = plugin.getClanManager().getClanByPlayer(playerIdStr);
            if (clan != null && !plugin.getClanManager().getPlayerClanMap().containsKey(playerIdStr)) {
                plugin.getClanManager().getPlayerClanMap().put(playerIdStr, clan.getClanName());
            }

            assert clan != null;
            List<String> offlineMessages = clan.retrieveAndClearOfflineMessagesForPlayer(playerIdStr);
            if (!offlineMessages.isEmpty()) {
                player.sendMessage("§a--- Сообщения кланового чата, пока вас не было в сети ---");
                for (String message : offlineMessages) {
                    player.sendMessage(message);
                }
                player.sendMessage("§a----------------------------------------------------");
                plugin.getDatabaseManager().saveClan(clan);
            }

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (player.isOnline()) {
                        String glowColor = clan.getGlowColor();
                        if (glowColor != null && !glowColor.equalsIgnoreCase("NONE")) {
                            plugin.getGlowManager().applyGlowToClan(clan);
                        }
                    }
                }
            }.runTaskLater(plugin, 3L);
        }

        String pendingInvitation = plugin.getClanManager().getPlayerInvitations().get(playerId);
        if (pendingInvitation != null) {
            plugin.sendPrefixedMessage(player, "clan-invite-pending");
        }

    }
}