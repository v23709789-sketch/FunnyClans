package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class PlayerQuitListener implements Listener {

    private final FunnyClans plugin;

    public PlayerQuitListener(FunnyClans plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuitEvent(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();

        plugin.getClanManager().clearPendingInvitation(playerUUID);
        plugin.getGlowManager().clearGlowCacheForPlayer(playerUUID);

        ClanData clan = plugin.getClanManager().getClanByPlayer(playerUUID.toString());
        if (clan != null) {
            String glowColor = clan.getGlowColor();
            if (glowColor != null && !glowColor.equalsIgnoreCase("NONE")) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    plugin.getGlowManager().applyGlowToClan(clan);
                }, 2L);
            }
        }

    }
}