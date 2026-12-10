package me.funnyclans.gui;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class PlayerManageGUI {

    private final FunnyClans plugin;
    private final ClanData clan;
    private final UUID targetUUID;
    private final String targetName;

    public PlayerManageGUI(FunnyClans plugin, ClanData clan, UUID targetUUID) {
        this.plugin = plugin;
        this.clan = clan;
        this.targetUUID = targetUUID;
        Player target = Bukkit.getPlayer(targetUUID);
        this.targetName = target != null ? target.getName() : Bukkit.getOfflinePlayer(targetUUID).getName();
    }

    public void open(Player viewer) {
        YamlConfiguration config = plugin.getMenuManager().getMenuConfig("player-manage");
        if (config == null) {
            plugin.getLogger().severe("Configuration 'player-manage' not found in MenuManager!");
            return;
        }

        String title = config.getString("menu-title", "&#FF1818Управление: {player}");
        title = title.replace("{player}", targetName);
        title = title.replace("{rank}", clan.getPlayerRank(targetUUID.toString()));
        int size = config.getInt("size", 54);

        PlayerManageGUIHolder holder = new PlayerManageGUIHolder(viewer, targetUUID, clan);
        Inventory inventory = Bukkit.createInventory(holder, size, ColorUtils.toComponent(title));

        ConfigurationSection itemsSection = config.getConfigurationSection("items");
        if (itemsSection != null) {
            for (String itemKey : itemsSection.getKeys(false)) {
                ConfigurationSection itemConfig = itemsSection.getConfigurationSection(itemKey);
                if (itemConfig != null) {
                    if (itemConfig.contains("item")) {
                        createAndPlaceItemOldStructure(itemKey, itemConfig, inventory);
                    } else {
                        createAndPlaceItemsNewStructure(itemKey, itemConfig, inventory);
                    }
                }
            }
        }

        viewer.openInventory(inventory);
    }

    private void createAndPlaceItemOldStructure(String itemKey, ConfigurationSection itemConfig, Inventory inventory) {
        ConfigurationSection itemSection = itemConfig.getConfigurationSection("item");
        if (itemSection == null) return;

        String materialName = itemSection.getString("material", "STONE");
        Material material = Material.getMaterial(materialName.toUpperCase());
        if (material == null) material = Material.STONE;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            if (itemConfig.isSet("permission")) {
                String permKey = itemConfig.getString("permission");
                boolean enabled = clan.hasPlayerPermission(targetUUID.toString(), permKey);
                item.setType(enabled ? Material.LIME_DYE : Material.GRAY_DYE);
                meta = item.getItemMeta();
                if (meta == null) return;
            }

            if (itemSection.isSet("skull") && meta instanceof SkullMeta skullMeta) {
                skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(targetUUID));
            }

            String displayName = itemSection.getString("display-name", "");
            displayName = displayName.replace("{player}", targetName);
            displayName = displayName.replace("{rank}", clan.getPlayerRank(targetUUID.toString()));
            meta.displayName(ColorUtils.toComponent(displayName));

            List<String> loreConfig = itemSection.getStringList("lore");
            List<net.kyori.adventure.text.Component> processedLore = new ArrayList<>();
            for (String line : loreConfig) {
                line = line.replace("{player}", targetName);
                line = line.replace("{rank}", clan.getPlayerRank(targetUUID.toString()));
                processedLore.add(ColorUtils.toComponent(line));
            }
            meta.lore(processedLore);

            meta.getPersistentDataContainer().set(
                    new NamespacedKey(plugin, "item_id"),
                    PersistentDataType.STRING,
                    itemKey
            );

            item.setItemMeta(meta);
        }

        int slot = itemSection.getInt("slot", -1);
        if (slot >= 0 && slot < inventory.getSize()) {
            inventory.setItem(slot, item);
        }
    }

    private void createAndPlaceItemsNewStructure(String itemKey, ConfigurationSection itemConfig, Inventory inventory) {
        String materialName = itemConfig.getString("material", "STONE");
        Material material = Material.getMaterial(materialName.toUpperCase());
        if (material == null) material = Material.STONE;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            if (itemConfig.isSet("permission")) {
                String permKey = itemConfig.getString("permission");
                boolean enabled = clan.hasPlayerPermission(targetUUID.toString(), permKey);
                item.setType(enabled ? Material.LIME_DYE : Material.GRAY_DYE);
                meta = item.getItemMeta();
                if (meta == null) return;
            }

            if (itemConfig.isSet("skull") && meta instanceof SkullMeta skullMeta) {
                skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(targetUUID));
            }

            String displayName = itemConfig.getString("display_name", "");
            displayName = displayName.replace("{player}", targetName);
            displayName = displayName.replace("{rank}", clan.getPlayerRank(targetUUID.toString()));
            meta.displayName(ColorUtils.toComponent(displayName));

            List<String> loreConfig = itemConfig.getStringList("lore");
            List<net.kyori.adventure.text.Component> processedLore = new ArrayList<>();
            for (String line : loreConfig) {
                line = line.replace("{player}", targetName);
                line = line.replace("{rank}", clan.getPlayerRank(targetUUID.toString()));
                processedLore.add(ColorUtils.toComponent(line));
            }
            meta.lore(processedLore);

            meta.getPersistentDataContainer().set(
                    new NamespacedKey(plugin, "item_id"),
                    PersistentDataType.STRING,
                    itemKey
            );

            item.setItemMeta(meta);
        }

        List<Integer> slots = itemConfig.getIntegerList("slots");
        if (!slots.isEmpty()) {
            for (int slot : slots) {
                if (slot >= 0 && slot < inventory.getSize()) {
                    inventory.setItem(slot, item.clone());
                }
            }
        } else {
            int singleSlot = itemConfig.getInt("slot", -1);
            if (singleSlot >= 0 && singleSlot < inventory.getSize()) {
                inventory.setItem(singleSlot, item);
            }
        }
    }
}