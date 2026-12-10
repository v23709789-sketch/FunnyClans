package me.funnyclans.gui;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.data.InventoryData;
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
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.stream.Collectors;

public class ClanStorageGUI {

    private final FunnyClans plugin;
    private final ClanData clan;
    private final YamlConfiguration config;

    private final String title;
    private final int size;

    public ClanStorageGUI(FunnyClans plugin, ClanData clan) {
        this.plugin = plugin;
        this.clan = clan;
        this.config = plugin.getMenuManager().getMenuConfig("storage");

        if (config == null) {
            plugin.getLogger().severe("Configuration 'storage' not found in MenuManager!");
            this.title = "&aХранилище клана";
            this.size = 54;
        } else {
            this.title = config.getString("menu-title", "&aХранилище клана");
            this.size = config.getInt("size", 54);
        }
    }

    public Inventory createInventory(Player player) {
        if (config == null) {
            plugin.getLogger().severe("Configuration is null. Cannot create inventory.");
            return null;
        }
        int unlockedSlots = plugin.getConfigManager().getStorageSlots(clan.getLevel());

        ClanStorageGUIHolder holder = new ClanStorageGUIHolder(player, null, this, clan);
        Inventory inventory = Bukkit.createInventory(holder, size, ColorUtils.toComponent(title));
        holder.setInventory(inventory);

        loadAllItems(inventory);
        addLockedSlots(inventory, unlockedSlots);
        loadStorageItems(inventory, unlockedSlots);
        return inventory;
    }

    public void open(Player player) {
        Inventory inventory = createInventory(player);
        if (inventory != null) {
            player.openInventory(inventory);
        }
    }

    private void loadStorageItems(Inventory inventory, int unlockedSlots) {
        InventoryData inventoryData = clan.getInventoryData();
        if (inventoryData != null && inventoryData.getItems() != null) {
            ItemStack[] items = inventoryData.getItems();
            for (int i = 0; i < Math.min(items.length, unlockedSlots); i++) {
                if (items[i] != null && items[i].getType() != Material.AIR) {
                    inventory.setItem(i, items[i].clone());
                }
            }
        }
    }

    private void loadAllItems(Inventory inventory) {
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
    }

    private void createAndPlaceItemOldStructure(String itemKey, ConfigurationSection itemConfig, Inventory inventory) {
        ConfigurationSection itemSection = itemConfig.getConfigurationSection("item");
        if (itemSection == null) return;

        String materialName = itemSection.getString("material", "STONE");
        Material material = Material.getMaterial(materialName.toUpperCase());
        if (material == null) material = Material.STONE;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        String displayName = itemSection.getString("display-name", materialName);
        if (meta != null) {
            meta.displayName(ColorUtils.toComponent(displayName));

            List<String> lore = itemSection.getStringList("lore");
            List<net.kyori.adventure.text.Component> coloredLore = lore.stream()
                    .map(ColorUtils::toComponent)
                    .collect(Collectors.toList());
            meta.lore(coloredLore);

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

        String displayName = itemConfig.getString("display_name", materialName);
        if (meta != null) {
            meta.displayName(ColorUtils.toComponent(displayName));

            List<String> lore = itemConfig.getStringList("lore");
            List<net.kyori.adventure.text.Component> coloredLore = lore.stream()
                    .map(ColorUtils::toComponent)
                    .collect(Collectors.toList());
            meta.lore(coloredLore);

            meta.getPersistentDataContainer().set(
                    new NamespacedKey(plugin, "item_id"),
                    PersistentDataType.STRING,
                    itemKey
            );

            item.setItemMeta(meta);
        }

        List<Integer> slots = itemConfig.getIntegerList("slots");
        if (!slots.isEmpty()) {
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

    private void addLockedSlots(Inventory inventory, int unlockedSlots) {
        int defaultLockedSlotsStart = plugin.getConfigManager().getDefaultLockedSlotsStart();
        int defaultLockedSlotsEnd = plugin.getConfigManager().getDefaultLockedSlotsEnd();

        for (int i = 0; i < inventory.getSize(); i++) {
            if (i >= defaultLockedSlotsStart && i <= defaultLockedSlotsEnd && i >= unlockedSlots) {
                ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
                ItemMeta meta = glass.getItemMeta();
                if (meta != null) {
                    meta.displayName(ColorUtils.toComponent(plugin.getMessageManager().getMessage("inventory-locked-message")));
                    List<net.kyori.adventure.text.Component> lore = List.of(
                            ColorUtils.toComponent(plugin.getMessageManager().getMessage("inventory-locked-level-up")),
                            ColorUtils.toComponent(plugin.getMessageManager().getMessage("inventory-locked-unlock"))
                    );
                    meta.lore(lore);
                    glass.setItemMeta(meta);
                }
                inventory.setItem(i, glass);
            }
        }
    }

    public void saveStorageContents(Inventory inventory) {
        int unlockedSlots = plugin.getConfigManager().getStorageSlots(clan.getLevel());
        ItemStack[] storageItems = new ItemStack[unlockedSlots];

        for (int i = 0; i < unlockedSlots; i++) {
            ItemStack item = inventory.getItem(i);
            if (item != null && item.getType() != Material.AIR) {
                storageItems[i] = item.clone();
            }
        }

        InventoryData inventoryData = new InventoryData(storageItems);
        clan.setInventoryData(inventoryData);
        plugin.getDatabaseManager().saveClan(clan);
    }

    public void syncAllViewers() {
        int unlockedSlots = plugin.getConfigManager().getStorageSlots(clan.getLevel());
        ItemStack[] savedItems = clan.getInventoryData().getItems();
        String clanName = clan.getClanName();

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            Inventory openInventory = viewer.getOpenInventory().getTopInventory();
            if (openInventory.getHolder() instanceof ClanStorageGUIHolder holder) {
                ClanData viewerClan = holder.getClan();
                if (viewerClan != null && viewerClan.getClanName().equalsIgnoreCase(clanName)) {
                    for (int i = 0; i < unlockedSlots; i++) {
                        ItemStack savedItem = (savedItems != null && i < savedItems.length) ? savedItems[i] : null;

                        if (savedItem != null && savedItem.getType() != Material.AIR) {
                            openInventory.setItem(i, savedItem.clone());
                        } else {
                            openInventory.setItem(i, null);
                        }
                    }
                    viewer.updateInventory();
                }
            }
        }
    }
}