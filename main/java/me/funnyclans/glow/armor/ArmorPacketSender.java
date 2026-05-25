package me.funnyclans.glow.armor;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import me.funnyclans.FunnyClans;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ArmorPacketSender {
    private final FunnyClans plugin;

    public ArmorPacketSender(FunnyClans plugin) {
        this.plugin = plugin;
    }

    public void sendColoredArmorPacket(Player viewer, int entityId, Color color) {
        if (!isPacketEventsAvailable() || viewer == null || !viewer.isOnline()) return;

        List<com.github.retrooper.packetevents.protocol.player.Equipment> coloredEquipment =
                createColoredArmorEquipment(color);

        WrapperPlayServerEntityEquipment packet =
                new WrapperPlayServerEntityEquipment(entityId, coloredEquipment);

        try {
            PacketEvents.getAPI().getPlayerManager().sendPacket(viewer, packet);
        } catch (Exception e) {
            if (plugin.getGlowManager().isEnabled()) {
                plugin.getLogger().warning("Error sending colored armor packet: " + e.getMessage());
            }
        }
    }

    public void sendRealArmorPacket(Player viewer, Player target) {
        if (!isPacketEventsAvailable() || viewer == null || !viewer.isOnline() ||
                target == null || !target.isOnline()) return;

        ItemStack[] realArmor = getRealArmor(target);
        List<com.github.retrooper.packetevents.protocol.player.Equipment> realEquipment =
                createEquipmentFromArmor(realArmor);

        WrapperPlayServerEntityEquipment packet =
                new WrapperPlayServerEntityEquipment(target.getEntityId(), realEquipment);

        try {
            PacketEvents.getAPI().getPlayerManager().sendPacket(viewer, packet);
        } catch (Exception e) {
            if (plugin.getGlowManager().isEnabled()) {
                plugin.getLogger().warning("Error sending real armor packet: " + e.getMessage());
            }
        }
    }

    private List<com.github.retrooper.packetevents.protocol.player.Equipment> createColoredArmorEquipment(Color color) {
        ItemStack[] coloredArmor = createColoredArmor(color);
        return Arrays.asList(
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.HELMET, SpigotConversionUtil.fromBukkitItemStack(coloredArmor[0])),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.CHEST_PLATE, SpigotConversionUtil.fromBukkitItemStack(coloredArmor[1])),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.LEGGINGS, SpigotConversionUtil.fromBukkitItemStack(coloredArmor[2])),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.BOOTS, SpigotConversionUtil.fromBukkitItemStack(coloredArmor[3]))
        );
    }

    private List<com.github.retrooper.packetevents.protocol.player.Equipment> createEquipmentFromArmor(ItemStack[] armor) {
        return Arrays.asList(
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.HELMET, SpigotConversionUtil.fromBukkitItemStack(armor[0])),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.CHEST_PLATE, SpigotConversionUtil.fromBukkitItemStack(armor[1])),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.LEGGINGS, SpigotConversionUtil.fromBukkitItemStack(armor[2])),
                new com.github.retrooper.packetevents.protocol.player.Equipment(
                        EquipmentSlot.BOOTS, SpigotConversionUtil.fromBukkitItemStack(armor[3]))
        );
    }

    private ItemStack[] createColoredArmor(Color color) {
        return new ItemStack[]{
                createColoredLeatherItem(Material.LEATHER_HELMET, color),
                createColoredLeatherItem(Material.LEATHER_CHESTPLATE, color),
                createColoredLeatherItem(Material.LEATHER_LEGGINGS, color),
                createColoredLeatherItem(Material.LEATHER_BOOTS, color)
        };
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

    private ItemStack[] getRealArmor(Player player) {
        return new ItemStack[]{
                player.getInventory().getHelmet() != null ? player.getInventory().getHelmet() : new ItemStack(Material.AIR),
                player.getInventory().getChestplate() != null ? player.getInventory().getChestplate() : new ItemStack(Material.AIR),
                player.getInventory().getLeggings() != null ? player.getInventory().getLeggings() : new ItemStack(Material.AIR),
                player.getInventory().getBoots() != null ? player.getInventory().getBoots() : new ItemStack(Material.AIR)
        };
    }

    private boolean isPacketEventsAvailable() {
        return PacketEvents.getAPI() != null;
    }
}