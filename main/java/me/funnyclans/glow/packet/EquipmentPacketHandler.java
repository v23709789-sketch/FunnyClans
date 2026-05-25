package me.funnyclans.glow.packet;

import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.glow.GlowManager;
import me.funnyclans.glow.cache.EntityCache;
import me.funnyclans.glow.cache.ColorCache;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class EquipmentPacketHandler {
    private final FunnyClans plugin;
    private final GlowManager glowManager;
    private final EntityCache entityCache;
    private final ColorCache colorCache;

    public EquipmentPacketHandler(FunnyClans plugin, GlowManager glowManager, EntityCache entityCache, ColorCache colorCache) {
        this.plugin = plugin;
        this.glowManager = glowManager;
        this.entityCache = entityCache;
        this.colorCache = colorCache;
    }

    public void handle(PacketSendEvent event) {
        if (!glowManager.isEnabled()) return;

        try {
            WrapperPlayServerEntityEquipment packet = new WrapperPlayServerEntityEquipment(event);
            int entityId = packet.getEntityId();

            Player viewer = event.getPlayer();
            UUID targetUUID = entityCache.getPlayerId(entityId);
            if (targetUUID == null) return;

            Player targetPlayer = Bukkit.getPlayer(targetUUID);
            if (targetPlayer == null || !targetPlayer.isOnline()) return;

            ClanData viewerClan = plugin.getClanManager().getClanByPlayer(viewer.getUniqueId().toString());
            ClanData targetClan = plugin.getClanManager().getClanByPlayer(targetUUID.toString());

            if (viewerClan == null || targetClan == null || !viewerClan.equals(targetClan)) {
                return;
            }

            String glowColorName = viewerClan.getGlowColor();
            if (glowColorName == null || glowColorName.equalsIgnoreCase("NONE")) {
                return;
            }

            Color color = glowManager.getBukkitColor(glowColorName);
            if (color == null) return;

            List<com.github.retrooper.packetevents.protocol.player.Equipment> coloredEquipment = createColoredArmorEquipment(color);
            packet.setEquipment(coloredEquipment);

            colorCache.put(viewer.getUniqueId(), targetUUID, color);

        } catch (Exception e) {
            if (glowManager.isEnabled()) {
                plugin.getLogger().warning("Error handling equipment packet: " + e.getMessage());
            }
        }
    }

    private List<com.github.retrooper.packetevents.protocol.player.Equipment> createColoredArmorEquipment(Color color) {
        ItemStack helmet = createColoredLeatherItem(Material.LEATHER_HELMET, color);
        ItemStack chestplate = createColoredLeatherItem(Material.LEATHER_CHESTPLATE, color);
        ItemStack leggings = createColoredLeatherItem(Material.LEATHER_LEGGINGS, color);
        ItemStack boots = createColoredLeatherItem(Material.LEATHER_BOOTS, color);

        return Arrays.asList(
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.HELMET,
                        SpigotConversionUtil.fromBukkitItemStack(helmet)
                ),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.CHEST_PLATE,
                        SpigotConversionUtil.fromBukkitItemStack(chestplate)
                ),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.LEGGINGS,
                        SpigotConversionUtil.fromBukkitItemStack(leggings)
                ),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.BOOTS,
                        SpigotConversionUtil.fromBukkitItemStack(boots)
                )
        );
    }

    private ItemStack createColoredLeatherItem(Material material, Color color) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta instanceof LeatherArmorMeta) {
            LeatherArmorMeta leatherMeta = (LeatherArmorMeta) meta;
            leatherMeta.setColor(color);
            leatherMeta.setDisplayName("§0");
            leatherMeta.setLore(Collections.emptyList());
            item.setItemMeta(leatherMeta);
        }

        return item;
    }
}