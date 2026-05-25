package me.funnyclans.glow.packet;

import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnPlayer;
import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.glow.GlowManager;
import me.funnyclans.glow.cache.EntityCache;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class SpawnPlayerPacketHandler {
    private final FunnyClans plugin;
    private final GlowManager glowManager;
    private final EntityCache entityCache;

    public SpawnPlayerPacketHandler(FunnyClans plugin, GlowManager glowManager, EntityCache entityCache) {
        this.plugin = plugin;
        this.glowManager = glowManager;
        this.entityCache = entityCache;
    }

    public void handle(PacketSendEvent event) {
        if (!glowManager.isEnabled()) return;

        try {
            WrapperPlayServerSpawnPlayer packet = new WrapperPlayServerSpawnPlayer(event);
            int entityId = packet.getEntityId();
            UUID playerUUID = packet.getUUID();
            entityCache.put(entityId, playerUUID);

            Player viewer = event.getPlayer();
            Player targetPlayer = Bukkit.getPlayer(playerUUID);
            if (targetPlayer == null) return;

            ClanData viewerClan = plugin.getClanManager().getClanByPlayer(viewer.getUniqueId().toString());
            ClanData targetClan = plugin.getClanManager().getClanByPlayer(playerUUID.toString());

            if (viewerClan == null || targetClan == null || !viewerClan.equals(targetClan)) {
                return;
            }

            String glowColorName = viewerClan.getGlowColor();
            if (glowColorName == null || glowColorName.equalsIgnoreCase("NONE")) {
                return;
            }

            Color color = glowManager.getBukkitColor(glowColorName);
            if (color == null) return;

            if (glowManager.isEnabled()) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (glowManager.isEnabled() && viewer.isOnline() && targetPlayer.isOnline()) {
                        sendColoredArmorPacket(viewer, targetPlayer.getEntityId(), color);
                    }
                }, 2L);
            }

        } catch (Exception e) {
            if (glowManager.isEnabled()) {
                plugin.getLogger().warning("Error handling spawn player packet: " + e.getMessage());
            }
        }
    }

    private void sendColoredArmorPacket(Player viewer, int entityId, Color color) {
        if (!isPacketEventsAvailable() || viewer == null || !viewer.isOnline()) return;

        List<Equipment> coloredEquipment = createColoredArmorEquipment(color);

        com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment packet =
                new com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment(entityId, coloredEquipment);

        try {
            com.github.retrooper.packetevents.PacketEvents.getAPI().getPlayerManager().sendPacket(viewer, packet);
        } catch (Exception e) {
            if (glowManager.isEnabled()) {
                plugin.getLogger().warning("Error sending colored armor packet: " + e.getMessage());
            }
        }
    }

    private List<com.github.retrooper.packetevents.protocol.player.Equipment> createColoredArmorEquipment(Color color) {
        org.bukkit.inventory.ItemStack helmet = createColoredLeatherItem(org.bukkit.Material.LEATHER_HELMET, color);
        org.bukkit.inventory.ItemStack chestplate = createColoredLeatherItem(org.bukkit.Material.LEATHER_CHESTPLATE, color);
        org.bukkit.inventory.ItemStack leggings = createColoredLeatherItem(org.bukkit.Material.LEATHER_LEGGINGS, color);
        org.bukkit.inventory.ItemStack boots = createColoredLeatherItem(org.bukkit.Material.LEATHER_BOOTS, color);

        return Arrays.asList(
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        com.github.retrooper.packetevents.protocol.player.EquipmentSlot.HELMET,
                        io.github.retrooper.packetevents.util.SpigotConversionUtil.fromBukkitItemStack(helmet)
                ),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        com.github.retrooper.packetevents.protocol.player.EquipmentSlot.CHEST_PLATE,
                        io.github.retrooper.packetevents.util.SpigotConversionUtil.fromBukkitItemStack(chestplate)
                ),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        com.github.retrooper.packetevents.protocol.player.EquipmentSlot.LEGGINGS,
                        io.github.retrooper.packetevents.util.SpigotConversionUtil.fromBukkitItemStack(leggings)
                ),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        com.github.retrooper.packetevents.protocol.player.EquipmentSlot.BOOTS,
                        io.github.retrooper.packetevents.util.SpigotConversionUtil.fromBukkitItemStack(boots)
                )
        );
    }

    private org.bukkit.inventory.ItemStack createColoredLeatherItem(org.bukkit.Material material, Color color) {
        org.bukkit.inventory.ItemStack item = new org.bukkit.inventory.ItemStack(material);
        org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();

        if (meta instanceof org.bukkit.inventory.meta.LeatherArmorMeta) {
            org.bukkit.inventory.meta.LeatherArmorMeta leatherMeta = (org.bukkit.inventory.meta.LeatherArmorMeta) meta;
            leatherMeta.setColor(color);
            leatherMeta.setDisplayName("§0");
            leatherMeta.setLore(java.util.Collections.emptyList());
            item.setItemMeta(leatherMeta);
        }

        return item;
    }

    private boolean isPacketEventsAvailable() {
        return com.github.retrooper.packetevents.PacketEvents.getAPI() != null;
    }
}