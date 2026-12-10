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
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class GlowGUI {

    private final FunnyClans plugin;
    private final YamlConfiguration config;
    private final String title;
    private final int size;

    public GlowGUI(FunnyClans plugin) {
        this.plugin = plugin;
        this.config = plugin.getMenuManager().getMenuConfig("glow");
        if (this.config == null) {
            plugin.getLogger().severe("Configuration 'glow' not found in MenuManager!");
            this.title = "&aНастройка подсветки брони";
            this.size = 54;
        } else {
            this.title = config.getString("menu-title", "&aНастройка подсветки брони");
            this.size = config.getInt("size", 54);
        }
    }

    public Inventory createInventory(Player player, ClanData clan) {
        if (config == null) {
            plugin.getLogger().severe("Glow config is null. Cannot create inventory.");
            return null;
        }

        Inventory inventory = Bukkit.createInventory(new GlowGUIHolder(player, null, clan, this), size, ColorUtils.toComponent(title));
        loadItems(inventory, clan);

        if (inventory.getHolder() instanceof GlowGUIHolder holder) {
            holder.inventory = inventory;
        }

        return inventory;
    }

    public void loadItems(Inventory inventory, ClanData clan) {
        ConfigurationSection itemsSection = config.getConfigurationSection("items");
        if (itemsSection == null) {
            plugin.getLogger().warning("No 'items' section found in glow.yml");
            return;
        }

        for (String itemKey : itemsSection.getKeys(false)) {
            ConfigurationSection itemConfig = itemsSection.getConfigurationSection(itemKey);
            if (itemConfig != null) {
                ItemStack item = null;
                List<Integer> slots = null;
                int singleSlot = -1;

                if (itemConfig.contains("item")) {
                    ConfigurationSection itemSection = itemConfig.getConfigurationSection("item");
                    if (itemSection != null) {
                        item = createItemFromConfig(itemSection, itemConfig, clan, itemKey);
                        singleSlot = itemSection.getInt("slot", -1);
                    }
                } else {
                    item = createItemFromConfig(itemConfig, itemConfig, clan, itemKey);
                    slots = itemConfig.getIntegerList("slots");
                    if (slots.isEmpty()) {
                        singleSlot = itemConfig.getInt("slot", -1);
                    }
                }

                if (item != null) {
                    if (slots != null && !slots.isEmpty()) {
                        for (int slot : slots) {
                            if (slot >= 0 && slot < inventory.getSize()) {
                                inventory.setItem(slot, item.clone());
                            }
                        }
                    } else if (singleSlot >= 0 && singleSlot < inventory.getSize()) {
                        inventory.setItem(singleSlot, item);
                    }
                }
            }
        }
    }

    private ItemStack createItemFromConfig(ConfigurationSection section, ConfigurationSection parentConfig, ClanData clan, String itemKey) {
        String materialName = section.getString("material", "STONE");
        Material material = Material.getMaterial(materialName.toUpperCase());
        if (material == null) material = Material.STONE;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta == null) return item;

        String displayName = section.getString("display-name", section.getString("display_name", materialName));

        String glowColor = clan != null ? clan.getGlowColor() : "NONE";
        if (glowColor == null) glowColor = "NONE";

        if (parentConfig.isSet("action")) {
            ConfigurationSection actionSection = parentConfig.getConfigurationSection("action");
            if (actionSection != null) {
                String actionType = actionSection.getString("type");

                if ("toggle_glow".equals(actionType)) {
                    boolean enabled = !glowColor.equalsIgnoreCase("NONE");
                    String status = enabled ? "§aВключена" : "§cВыключена";
                    displayName = displayName.replace("{status}", status);

                    item.setType(enabled ? Material.LIME_DYE : Material.GRAY_DYE);
                    meta = item.getItemMeta();
                    if (meta == null) return item;
                }
            }
        }

        meta.displayName(ColorUtils.toComponent(displayName));

        List<String> loreConfig = section.getStringList("lore");
        List<net.kyori.adventure.text.Component> processedLore = new ArrayList<>();
        for (String line : loreConfig) {
            String processedLine = line;

            if (parentConfig.isSet("action")) {
                ConfigurationSection actionSection = parentConfig.getConfigurationSection("action");
                if (actionSection != null) {
                    String actionType = actionSection.getString("type");
                    if ("set_glow_color".equals(actionType)) {
                        String glowColorValue = actionSection.getString("value", "NONE");
                        if (glowColor.equalsIgnoreCase(glowColorValue)) {
                            processedLine = processedLine + "\n" + "§a[Выбрано]";
                        }
                    }
                }
            }

            if (processedLine.contains("{current_glow_color}")) {
                String colorDisplayName = glowColor.equalsIgnoreCase("NONE")
                        ? "§cНет" : plugin.getGlowManager().getColorDisplayName(glowColor);
                processedLine = processedLine.replace("{current_glow_color}", colorDisplayName);
            }

            if (processedLine.contains("{status}")) {
                boolean enabled = !glowColor.equalsIgnoreCase("NONE");
                String status = enabled ? "§aВключена" : "§cВыключена";
                processedLine = processedLine.replace("{status}", status);
            }

            processedLore.add(ColorUtils.toComponent(processedLine));
        }
        meta.lore(processedLore);

        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.addItemFlags(ItemFlag.HIDE_DYE);

        meta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "item_id"),
                PersistentDataType.STRING,
                itemKey
        );

        item.setItemMeta(meta);
        return item;
    }

    public void open(Player player) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }
        Inventory inventory = createInventory(player, clan);
        if (inventory != null) {
            player.openInventory(inventory);
        }
    }
}