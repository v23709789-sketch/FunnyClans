package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class ClanPointsListeners implements Listener {

    private final FunnyClans plugin;

    public ClanPointsListeners(FunnyClans plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

        if (clan != null) {
            int pointsToAdd = plugin.getConfigManager().getPointsPerBlockBreak();
            clan.addPoints(pointsToAdd);
            plugin.getDatabaseManager().saveClan(clan);
            if (plugin.getConfigManager().shouldSendPointsMessages()) {
                String message = plugin.getMessageManager().getMessage("points-block-break")
                        .replace("{points}", String.valueOf(pointsToAdd));
                player.sendMessage(plugin.getPrefix() + message);
            }
            plugin.getClanManager().checkAndUpgradeClan(clan);
        }
    }

    @EventHandler
    public void onPlayerKill(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();

        if (killer != null) {
            ClanData clan = plugin.getClanManager().getClanByPlayer(killer.getUniqueId().toString());

            if (clan != null) {
                int pointsToAdd = plugin.getConfigManager().getPointsPerPlayerKill();
                clan.addPoints(pointsToAdd);
                plugin.getDatabaseManager().saveClan(clan);
                if (plugin.getConfigManager().shouldSendPointsMessages()) {
                    String message = plugin.getMessageManager().getMessage("points-player-kill")
                            .replace("{points}", String.valueOf(pointsToAdd));
                    killer.sendMessage(plugin.getPrefix() + message);
                }
                plugin.getClanManager().checkAndUpgradeClan(clan);
            }
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Player) return;

        Player killer = event.getEntity().getKiller();
        if (killer == null) {
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(killer.getUniqueId().toString());
        if (clan != null) {
            plugin.getClanManager().addPointsForMobKill(clan, event.getEntityType(), killer);
        }
    }
}