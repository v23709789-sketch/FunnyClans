package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.config.MenuManager;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.*;
import me.funnyclans.utils.ColorUtils;
import net.kyori.adventure.text.serializer.plain.PlainComponentSerializer;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class ItemClickGUI implements Listener {

    private final FunnyClans plugin;
    private final PlainComponentSerializer plainTextSerializer = PlainComponentSerializer.plain();
    private final MenuClickHandler menuClickHandler;
    private final StorageClickHandler storageClickHandler;
    private final PlayerManageClickHandler playerManageClickHandler;

    public ItemClickGUI(FunnyClans plugin) {
        this.plugin = plugin;
        this.menuClickHandler = new MenuClickHandler(plugin);
        this.storageClickHandler = new StorageClickHandler(plugin);
        this.playerManageClickHandler = new PlayerManageClickHandler(plugin);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory inventory = event.getInventory();
        if (inventory == null || event.getClickedInventory() == null) return;

        Player player = (Player) event.getWhoClicked();

        if (inventory.getHolder() instanceof PlayerManageGUIHolder) {
            playerManageClickHandler.handle(event, player);
            return;
        }

        if (!(inventory.getHolder() instanceof ClanInfoGUIHolder ||
                inventory.getHolder() instanceof ClanStorageGUIHolder ||
                inventory.getHolder() instanceof ClanMenuGUIHolder ||
                inventory.getHolder() instanceof GlowGUIHolder)) {
            return;
        }

        String menuTitle = ColorUtils.stripColor(plainTextSerializer.serialize(event.getView().title()));
        MenuManager menuManager = plugin.getMenuManager();
        YamlConfiguration currentConfig = null;
        String currentMenuId = null;

        for (String menuId : menuManager.getMenuConfigs().keySet()) {
            YamlConfiguration config = menuManager.getMenuConfig(menuId);
            String configTitle = ColorUtils.stripColor(ColorUtils.colorize(config.getString("menu-title", "")));

            if (configTitle.equals(menuTitle)) {
                currentConfig = config;
                currentMenuId = menuId;
                break;
            }
        }

        if (currentConfig == null) {
            return;
        }

        if (currentMenuId.equals("storage")) {
            storageClickHandler.handle(event, player, currentConfig);
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) {
            if (event.getClickedInventory() == inventory) {
                event.setCancelled(true);
            }
            return;
        }

        if (event.getClickedInventory() == inventory) {
            event.setCancelled(true);
        }

        if (inventory.getHolder() instanceof ClanInfoGUIHolder clanInfoHolder) {
            if (clickedItem.getType() == Material.PLAYER_HEAD) {
                ClanData clan = clanInfoHolder.getClan();
                ConfigurationSection itemsSection = currentConfig.getConfigurationSection("items");
                if (itemsSection != null) {
                    ConfigurationSection membersSection = itemsSection.getConfigurationSection("members");
                    if (membersSection != null) {
                        int startSlot = membersSection.getInt("start-slot", 9);
                        int clickedSlot = event.getSlot();
                        java.util.List<String> members = clan.getMembers();
                        int memberIndex = clickedSlot - startSlot;
                        if (memberIndex >= 0 && memberIndex < members.size()) {
                            UUID targetUUID = UUID.fromString(members.get(memberIndex));
                            PlayerManageGUI manageGUI = new PlayerManageGUI(plugin, clan, targetUUID);
                            manageGUI.open(player);
                            event.setCancelled(true);
                            return;
                        }
                    }
                }
            }
        }

        ItemMeta meta = clickedItem.getItemMeta();
        if (meta == null || meta.getDisplayName() == null) {
            if (inventory.getHolder() instanceof GlowGUIHolder) {
                event.setCancelled(true);
            }
            return;
        }

        String itemName = meta.getDisplayName();
        String strippedItemName = ColorUtils.stripColor(itemName);

        ConfigurationSection itemsSection = currentConfig.getConfigurationSection("items");
        if (itemsSection == null) {
            plugin.getLogger().warning("No 'items' section found in menu configuration: " + currentMenuId);
            return;
        }

        boolean itemWithActionFound = false;
        for (String itemKey : itemsSection.getKeys(false)) {
            ConfigurationSection itemConfig = itemsSection.getConfigurationSection(itemKey);
            if (itemConfig != null) {
                if (itemConfig.isSet("display_name") || itemConfig.isSet("item.display-name")) {
                    String displayName = itemConfig.getString("display_name",
                            itemConfig.getString("item.display-name", ""));
                    if (!displayName.isEmpty()) {
                        String processedDisplayName = ColorUtils.colorize(displayName);
                        String strippedDisplayName = ColorUtils.stripColor(processedDisplayName);

                        if (strippedItemName.equals(strippedDisplayName)) {
                            if (itemConfig.contains("action")) {
                                menuClickHandler.performAction(itemConfig, player, event, currentMenuId);
                                itemWithActionFound = true;
                            }
                            break;
                        }
                    }
                }
            }
        }

        if (itemWithActionFound) {
            event.setCancelled(true);
        }
    }
}