package me.funnyclans.glow;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.glow.armor.ArmorPacketSender;
import me.funnyclans.glow.cache.EntityCache;
import me.funnyclans.glow.cache.ColorCache;
import me.funnyclans.glow.color.ColorManager;
import me.funnyclans.glow.listener.GlowPacketListener;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.entity.Player;

import java.util.UUID;

public class GlowManager {
    private final FunnyClans plugin;
    private final EntityCache entityCache;
    private final ColorCache colorCache;
    private final ColorManager colorManager;
    private final ArmorPacketSender armorPacketSender;
    private GlowPacketListener packetListener;
    private boolean isEnabled = true;

    public GlowManager(FunnyClans plugin) {
        this.plugin = plugin;
        this.entityCache = new EntityCache();
        this.colorCache = new ColorCache();
        this.colorManager = new ColorManager();
        this.armorPacketSender = new ArmorPacketSender(plugin);
        setupPacketEvents();
    }

    private void setupPacketEvents() {
        this.packetListener = new GlowPacketListener(plugin, this);
        packetListener.register();
    }

    public void sendRealArmorPacket(Player viewer, Player target) {
        if (!isEnabled || viewer == null || !viewer.isOnline() || target == null || !target.isOnline()) return;
        armorPacketSender.sendRealArmorPacket(viewer, target);
    }

    public void handlePlayerKickedFromClan(ClanData clan, UUID kickedPlayerId) {
        if (clan == null || kickedPlayerId == null) return;

        Player kickedPlayer = Bukkit.getPlayer(kickedPlayerId);
        if (kickedPlayer != null && kickedPlayer.isOnline()) {
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                sendRealArmorPacket(viewer, kickedPlayer);
            }
        }

        if (kickedPlayer != null && kickedPlayer.isOnline()) {
            for (String memberId : clan.getMemberIds()) {
                UUID memberUUID = UUID.fromString(memberId);
                if (memberUUID.equals(kickedPlayerId)) continue;

                Player member = Bukkit.getPlayer(memberUUID);
                if (member != null && member.isOnline()) {
                    sendRealArmorPacket(kickedPlayer, member);
                }
            }
        }

        for (String memberId : clan.getMemberIds()) {
            UUID memberUUID = UUID.fromString(memberId);
            if (memberUUID.equals(kickedPlayerId)) continue;

            Player member = Bukkit.getPlayer(memberUUID);
            if (member != null && member.isOnline() && kickedPlayer != null && kickedPlayer.isOnline()) {
                sendRealArmorPacket(member, kickedPlayer);
            }
        }

        clearGlowCacheForPlayer(kickedPlayerId);
    }

    public void handleGlowSelection(Player player, String colorName) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        clan.setGlowColor(colorName);
        plugin.getDatabaseManager().saveClan(clan);
        applyGlowToClan(clan);
    }

    public void applyGlowToPlayer(Player target, ClanData clan, String colorName) {
        if (colorName == null || colorName.equalsIgnoreCase("NONE")) {
            for (String memberId : clan.getMemberIds()) {
                Player viewer = Bukkit.getPlayer(UUID.fromString(memberId));
                if (viewer != null && viewer.isOnline() && !viewer.equals(target)) {
                    sendRealArmorPacket(viewer, target);
                }
            }
            return;
        }

        Color color = getBukkitColor(colorName);
        if (color == null) return;

        for (String memberId : clan.getMemberIds()) {
            Player viewer = Bukkit.getPlayer(UUID.fromString(memberId));
            if (viewer != null && viewer.isOnline() && !viewer.equals(target)) {
                armorPacketSender.sendColoredArmorPacket(viewer, target.getEntityId(), color);
            }
        }
    }

    public void applyGlowToClan(ClanData clan) {
        if (clan == null || !isEnabled) return;

        String colorName = clan.getGlowColor();
        if (colorName == null || colorName.equalsIgnoreCase("NONE")) {
            removeGlowFromClan(clan);
            return;
        }

        Color color = colorManager.getBukkitColor(colorName);
        if (color == null) return;

        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null && member.isOnline()) {
                entityCache.put(member.getEntityId(), member.getUniqueId());
            }
        }

        for (String viewerId : clan.getMemberIds()) {
            Player viewer = Bukkit.getPlayer(UUID.fromString(viewerId));
            if (viewer != null && viewer.isOnline()) {
                for (String targetId : clan.getMemberIds()) {
                    Player target = Bukkit.getPlayer(UUID.fromString(targetId));
                    if (target != null && target.isOnline() && !viewer.equals(target)) {
                        String personalColor = clan.getPlayerGlowColor(target.getUniqueId());
                        if (personalColor != null) {
                            Color personalBukkitColor = colorManager.getBukkitColor(personalColor);
                            if (personalBukkitColor != null) {
                                armorPacketSender.sendColoredArmorPacket(viewer, target.getEntityId(), personalBukkitColor);
                                colorCache.put(viewer.getUniqueId(), target.getUniqueId(), personalBukkitColor);
                                continue;
                            }
                        }
                        armorPacketSender.sendColoredArmorPacket(viewer, target.getEntityId(), color);
                        colorCache.put(viewer.getUniqueId(), target.getUniqueId(), color);
                    }
                }
            }
        }
    }

    public void removeGlowFromClan(ClanData clan) {
        if (clan == null || !isEnabled) return;

        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null && member.isOnline()) {
                for (Player viewer : Bukkit.getOnlinePlayers()) {
                    if (viewer.canSee(member)) {
                        sendRealArmorPacket(viewer, member);
                    }
                }
                clearGlowCacheForPlayer(member.getUniqueId());
            }
        }
    }

    public void clearAllCachesForClan(ClanData clan) {
        if (clan == null) return;
        entityCache.clearForClan(clan);
        colorCache.clearForClan(clan);
    }

    public void clearGlowCacheForPlayer(UUID playerId) {
        entityCache.removePlayer(playerId);
        colorCache.clearForPlayer(playerId);
    }

    public Color getBukkitColor(String colorName) {
        return colorManager.getBukkitColor(colorName);
    }

    public String getColorDisplayName(String colorName) {
        return colorManager.getColorDisplayName(colorName);
    }

    public void disable() {
        isEnabled = false;
        entityCache.clear();
        colorCache.clear();
        if (packetListener != null) {
            packetListener.unregister();
        }
    }

    public EntityCache getEntityCache() { return entityCache; }
    public ColorCache getColorCache() { return colorCache; }
    public boolean isEnabled() { return isEnabled; }
}