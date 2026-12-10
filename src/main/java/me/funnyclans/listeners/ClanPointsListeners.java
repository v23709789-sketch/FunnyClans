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
        if (event.isCancelled()) return;

        Player player = event.getPlayer();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan != null) {
            plugin.getClanManager().getClanPointsHandler().addPointsForBlockBreak(clan, player);
        }
    }

    @EventHandler
    public void onPlayerKill(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null) {
            ClanData clan = plugin.getClanManager().getClanByPlayer(killer.getUniqueId().toString());
            if (clan != null) {
                plugin.getClanManager().getClanPointsHandler().addPointsForPlayerKill(clan, killer);
            }
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Player) return;

        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        ClanData clan = plugin.getClanManager().getClanByPlayer(killer.getUniqueId().toString());
        if (clan != null) {
            plugin.getClanManager().getClanPointsHandler().addPointsForMobKill(clan, event.getEntityType(), killer);
        }
    }
}