package me.funnyclans.gui;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.stream.Collectors;

public class ClanMenuGUI {

    private final FunnyClans plugin;
    private final YamlConfiguration config;
    private final Component title;
    private final int size;

    public ClanMenuGUI(FunnyClans plugin) {
        this.plugin = plugin;
        this.config = plugin.getMenuManager().getMenuConfig("menu");
        if (this.config == null) {
            plugin.getLogger().severe("Configuration 'menu' not found in MenuManager!");
        }
        this.title = (config != null && config.getString("menu-title") != null) ?
                Component.text(ColorUtils.colorize(config.getString("menu-title"))) :
                Component.text(ColorUtils.colorize("&8Главное Меню Клана"));
        this.size = config.getInt("size", 27);
    }

    public Inventory createInventory(ClanData clan) {
        if (config == null) {
            plugin.getLogger().severe("Configuration is null. Cannot create inventory.");
            return null;
        }

        Inventory inventory = Bukkit.createInventory(new ClanMenuGUIHolder(null), size, title);

        ConfigurationSection itemsSection = config.getConfigurationSection("items");
        if (itemsSection != null) {
            for (String itemKey : itemsSection.getKeys(false)) {
                ConfigurationSection itemConfig = itemsSection.getConfigurationSection(itemKey);
                if (itemConfig != null) {
                    if (itemConfig.contains("item")) {
                        createAndPlaceItemOldStructure(itemConfig, inventory, clan);
                    } else {
                        createAndPlaceItemsNewStructure(itemConfig, inventory, clan);
                    }
                }
            }
        }

        return inventory;
    }

    private void createAndPlaceItemOldStructure(ConfigurationSection itemConfig, Inventory inventory, ClanData clan) {
        ConfigurationSection itemSection = itemConfig.getConfigurationSection("item");
        if (itemSection == null) return;

        ConfigurationSection actionSection = itemConfig.getConfigurationSection("action");
        if (actionSection != null && "open_menu".equals(actionSection.getString("type"))
                && "storage".equals(actionSection.getString("value"))) {
            if (!plugin.getConfigManager().isStorageEnabled()) {
                return;
            }
        }

        String materialName = itemSection.getString("material", "STONE");
        Material material;
        try {
            material = Material.valueOf(materialName.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid material name in menu.yml: " + materialName + ". Using STONE instead.");
            material = Material.STONE;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        String displayName = itemSection.getString("display-name", materialName);
        if (meta != null) {
            meta.setDisplayName(ColorUtils.colorize(displayName));

            List<String> lore = itemSection.getStringList("lore");
            if (lore != null && !lore.isEmpty()) {
                List<String> coloredLore = lore.stream()
                        .map(s -> replacePlaceholders(s, clan))
                        .map(ColorUtils::colorize)
                        .collect(Collectors.toList());
                meta.setLore(coloredLore);
            }
            item.setItemMeta(meta);
        }

        int slot = itemSection.getInt("slot", -1);
        if (slot >= 0 && slot < inventory.getSize()) {
            inventory.setItem(slot, item);
        }
    }

    private void createAndPlaceItemsNewStructure(ConfigurationSection itemConfig, Inventory inventory, ClanData clan) {
        ConfigurationSection actionSection = itemConfig.getConfigurationSection("action");
        if (actionSection != null && "open_menu".equals(actionSection.getString("type"))
                && "storage".equals(actionSection.getString("value"))) {
            if (!plugin.getConfigManager().isStorageEnabled()) {
                return;
            }
        }

        String materialName = itemConfig.getString("material", "STONE");
        Material material;
        try {
            material = Material.valueOf(materialName.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid material name in menu.yml: " + materialName + ". Using STONE instead.");
            material = Material.STONE;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        String displayName = itemConfig.getString("display_name", materialName);
        if (meta != null) {
            meta.setDisplayName(ColorUtils.colorize(displayName));

            List<String> lore = itemConfig.getStringList("lore");
            if (lore != null && !lore.isEmpty()) {
                List<String> coloredLore = lore.stream()
                        .map(s -> replacePlaceholders(s, clan))
                        .map(ColorUtils::colorize)
                        .collect(Collectors.toList());
                meta.setLore(coloredLore);
            }
            item.setItemMeta(meta);
        }

        List<Integer> slots = itemConfig.getIntegerList("slots");
        if (slots != null && !slots.isEmpty()) {
            for (Integer slot : slots) {
                if (slot >= 0 && slot < inventory.getSize()) {
                    inventory.setItem(slot, item);
                }
            }
        } else {
            int singleSlot = itemConfig.getInt("slot", -1);
            if (singleSlot >= 0 && singleSlot < inventory.getSize()) {
                inventory.setItem(singleSlot, item);
            }
        }
    }

    private String replacePlaceholders(String text, ClanData clan) {
        if (clan == null) {
            return text.replace("{clan_name}", "N/A")
                    .replace("{clan_level}", "N/A")
                    .replace("{clan_points}", "N/A")
                    .replace("{required_points}", "N/A")
                    .replace("{balance_limit}", "N/A")
                    .replace("{home_points}", "N/A")
                    .replace("{upgrade_cost}", "N/A");
        }

        int requiredPoints = plugin.getConfigManager().getUpgradePoints(clan.getLevel());

        return text.replace("{clan_name}", clan.getClanName())
                .replace("{clan_level}", String.valueOf(clan.getLevel()))
                .replace("{clan_points}", String.valueOf(clan.getPoints()))
                .replace("{required_points}", String.valueOf(requiredPoints))
                .replace("{balance_limit}", String.valueOf(plugin.getConfigManager().getMaxBalanceCapacity(clan.getLevel())))
                .replace("{home_points}", String.valueOf(plugin.getConfigManager().getMaxBases(clan.getLevel())))
                .replace("{upgrade_cost}", String.valueOf(requiredPoints));
    }

    public void open(Player player) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        Inventory inventory = createInventory(clan);
        if (inventory != null) {
            player.openInventory(inventory);
        }
    }
}