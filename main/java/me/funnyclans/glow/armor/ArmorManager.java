package me.funnyclans.glow.armor;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.glow.cache.EntityCache;
import me.funnyclans.glow.cache.ColorCache;
import me.funnyclans.glow.color.ColorManager;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class ArmorManager {
    public final FunnyClans plugin;
    private final ColorManager colorManager;
    private final ArmorPacketSender packetSender;

    public ArmorManager(FunnyClans plugin, ColorManager colorManager) {
        this.plugin = plugin;
        this.colorManager = colorManager;
        this.packetSender = new ArmorPacketSender(plugin);
    }

    public void applyGlowToClan(ClanData clan, EntityCache entityCache, ColorCache colorCache) {
        if (clan == null) return;

        String colorName = clan.getGlowColor();
        if (colorName == null || colorName.equalsIgnoreCase("NONE")) {
            removeGlowFromClan(clan, entityCache, colorCache);
            return;
        }

        Color color = colorManager.getBukkitColor(colorName);
        if (color == null) return;

        List<String> memberIds = clan.getMemberIds();
        List<Player> onlineMembers = new ArrayList<>();

        for (String memberId : memberIds) {
            Player member = Bukkit.getPlayer(java.util.UUID.fromString(memberId));
            if (member != null && member.isOnline()) {
                onlineMembers.add(member);
                entityCache.put(member.getEntityId(), member.getUniqueId());
            }
        }

        for (Player viewer : onlineMembers) {
            for (Player target : onlineMembers) {
                if (!viewer.equals(target)) {
                    packetSender.sendColoredArmorPacket(viewer, target.getEntityId(), color);
                    colorCache.put(viewer.getUniqueId(), target.getUniqueId(), color);
                }
            }
        }
    }

    public void removeGlowFromClan(ClanData clan, EntityCache entityCache, ColorCache colorCache) {
        if (clan == null) return;

        List<String> memberIds = clan.getMemberIds();
        for (String memberId : memberIds) {
            Player member = Bukkit.getPlayer(java.util.UUID.fromString(memberId));
            if (member != null && member.isOnline()) {
                for (Player viewer : Bukkit.getOnlinePlayers()) {
                    if (viewer.canSee(member)) {
                        packetSender.sendRealArmorPacket(viewer, member);
                    }
                }

                entityCache.removePlayer(member.getUniqueId());
                colorCache.clearForPlayer(member.getUniqueId());
            }
        }
    }
}