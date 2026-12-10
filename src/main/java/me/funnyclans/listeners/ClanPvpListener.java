package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.projectiles.ProjectileSource;

public class ClanPvpListener implements Listener {

    private final FunnyClans plugin;

    public ClanPvpListener(FunnyClans plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }

        Player damager = null;
        if (event.getDamager() instanceof Player) {
            damager = (Player) event.getDamager();
        } else if (event.getDamager() instanceof Projectile projectile) {
            ProjectileSource shooter = projectile.getShooter();
            if (shooter instanceof Player) {
                damager = (Player) shooter;
            }
        } else if (event.getDamager() instanceof AreaEffectCloud) {
            return;
        }

        if (damager == null) {
            return;
        }

        ClanData damagerClan = plugin.getClanManager().getClanByPlayer(damager.getUniqueId().toString());
        ClanData victimClan = plugin.getClanManager().getClanByPlayer(victim.getUniqueId().toString());

        if (damagerClan == null || victimClan == null) {
            return;
        }

        if (damagerClan.equals(victimClan) && !damagerClan.isPvpWithAllies()) {
            event.setCancelled(true);

            String actionBarMessage = plugin.getMessageManager().getMessage("clan-pvp-disabled-actionbar");
            damager.sendActionBar(me.funnyclans.utils.ColorUtils.toComponent(actionBarMessage));
        }
    }
}