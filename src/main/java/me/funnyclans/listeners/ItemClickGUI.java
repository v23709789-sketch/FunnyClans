package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.config.MenuManager;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.*;
import me.funnyclans.utils.ColorUtils;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;
import java.util.UUID;

public class ItemClickGUI implements Listener {

    private final FunnyClans plugin;
    private final PlainComponentSerializer plainTextSerializer = PlainComponentSerializer.plain();
    private final LegacyComponentSerializer legacySerializer = LegacyComponentSerializer.legacySection();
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
        if (event.getClickedInventory() == null) return;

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

            if (configTitle.contains("{member_name}")) {
                String prefix = configTitle.substring(0, configTitle.indexOf("{member_name}"));
                String suffix = configTitle.substring(configTitle.indexOf("{member_name}") + "{member_name}".length());

                if (menuTitle.startsWith(prefix) && menuTitle.endsWith(suffix)) {
                    currentConfig = config;
                    currentMenuId = menuId;
                    break;
                }
            }
        }

        if (currentConfig == null) {
            event.setCancelled(true);
            return;
        }

        if (currentMenuId.equals("storage")) {
            storageClickHandler.handle(event, player, currentConfig);
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) {
            event.setCancelled(true);
            return;
        }

        ItemMeta clickedMeta = clickedItem.getItemMeta();
        String targetUUIDStr = null;
        if (clickedMeta != null) {
            targetUUIDStr = clickedMeta.getPersistentDataContainer().get(
                    new NamespacedKey(plugin, "target_uuid"),
                    PersistentDataType.STRING
            );
        }

        if (currentMenuId.equals("player-glow") && clickedItem.getType() == Material.PLAYER_HEAD && targetUUIDStr != null) {
            UUID targetUUID = UUID.fromString(targetUUIDStr);
            String memberName = Bukkit.getOfflinePlayer(targetUUID).getName();
            if (memberName == null) memberName = "Неизвестный";
            ClanMenuGUI memberGlowGUI = new ClanMenuGUI(plugin);
            memberGlowGUI.open(player, "member-glow", targetUUID.toString(), memberName);
            event.setCancelled(true);
            return;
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

        String itemId = null;
        if (clickedMeta != null) {
            itemId = clickedMeta.getPersistentDataContainer().get(
                    new NamespacedKey(plugin, "item_id"),
                    PersistentDataType.STRING
            );
        }

        if (itemId != null) {
            ConfigurationSection itemsSection = currentConfig.getConfigurationSection("items");
            if (itemsSection != null) {
                ConfigurationSection itemConfig = itemsSection.getConfigurationSection(itemId);
                if (itemConfig != null && itemConfig.contains("action")) {
                    if (currentMenuId.equals("member-glow") && targetUUIDStr != null) {
                        ConfigurationSection actionSection = itemConfig.getConfigurationSection("action");
                        if (actionSection != null && "set_member_glow_color".equals(actionSection.getString("type"))) {
                            String colorValue = actionSection.getString("value", "NONE");
                            UUID targetUUID = UUID.fromString(targetUUIDStr);
                            ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

                            if (clan != null) {
                                clan.setPlayerGlowColor(targetUUID, colorValue.equalsIgnoreCase("NONE") ? null : colorValue);
                                plugin.getDatabaseManager().saveClan(clan);

                                Player target = Bukkit.getPlayer(targetUUID);
                                if (target != null && target.isOnline()) {
                                    plugin.getGlowManager().applyGlowToPlayer(target, clan, colorValue);
                                }

                                String colorName = colorValue.equalsIgnoreCase("NONE") ? "Нет" : plugin.getGlowManager().getColorDisplayName(colorValue);
                                plugin.sendPrefixedMessage(player, "member-glow-set",
                                        "{player}", Bukkit.getOfflinePlayer(targetUUID).getName(),
                                        "{color}", colorName);
                            }
                        } else {
                            menuClickHandler.performAction(itemConfig, player, event, currentMenuId);
                        }
                    } else {
                        menuClickHandler.performAction(itemConfig, player, event, currentMenuId);
                    }
                    event.setCancelled(true);
                    return;
                }
            }
        }

        ItemMeta meta = clickedItem.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            event.setCancelled(true);
            return;
        }

        String itemName = "";
        if (meta.displayName() != null) {
            itemName = legacySerializer.serialize(Objects.requireNonNull(meta.displayName()));
        }

        String strippedItemName = ColorUtils.stripColor(itemName);

        ConfigurationSection itemsSection = currentConfig.getConfigurationSection("items");
        if (itemsSection == null) {
            event.setCancelled(true);
            return;
        }

        for (String itemKey : itemsSection.getKeys(false)) {
            ConfigurationSection itemConfig = itemsSection.getConfigurationSection(itemKey);
            if (itemConfig != null) {
                String displayName = null;

                if (itemConfig.isSet("display_name")) {
                    displayName = itemConfig.getString("display_name", "");
                } else if (itemConfig.isSet("display-name")) {
                    displayName = itemConfig.getString("display-name", "");
                } else if (itemConfig.contains("item")) {
                    ConfigurationSection itemSection = itemConfig.getConfigurationSection("item");
                    if (itemSection != null) {
                        if (itemSection.isSet("display-name")) {
                            displayName = itemSection.getString("display-name", "");
                        } else if (itemSection.isSet("display_name")) {
                            displayName = itemSection.getString("display_name", "");
                        }
                    }
                }

                if (displayName != null && !displayName.isEmpty()) {
                    String processedDisplayName = ColorUtils.colorize(displayName);
                    String strippedDisplayName = ColorUtils.stripColor(processedDisplayName);

                    if (strippedItemName.equals(strippedDisplayName)) {
                        if (itemConfig.contains("action")) {
                            if (currentMenuId.equals("member-glow") && targetUUIDStr != null) {
                                ConfigurationSection actionSection = itemConfig.getConfigurationSection("action");
                                if (actionSection != null && "set_member_glow_color".equals(actionSection.getString("type"))) {
                                    String colorValue = actionSection.getString("value", "NONE");
                                    UUID targetUUID = UUID.fromString(targetUUIDStr);
                                    ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

                                    if (clan != null) {
                                        clan.setPlayerGlowColor(targetUUID, colorValue.equalsIgnoreCase("NONE") ? null : colorValue);
                                        plugin.getDatabaseManager().saveClan(clan);

                                        Player target = Bukkit.getPlayer(targetUUID);
                                        if (target != null && target.isOnline()) {
                                            plugin.getGlowManager().applyGlowToPlayer(target, clan, colorValue);
                                        }

                                        String colorName = colorValue.equalsIgnoreCase("NONE") ? "Нет" : plugin.getGlowManager().getColorDisplayName(colorValue);
                                        plugin.sendPrefixedMessage(player, "member-glow-set",
                                                "{player}", Bukkit.getOfflinePlayer(targetUUID).getName(),
                                                "{color}", colorName);
                                    }
                                } else {
                                    menuClickHandler.performAction(itemConfig, player, event, currentMenuId);
                                }
                            } else {
                                menuClickHandler.performAction(itemConfig, player, event, currentMenuId);
                            }
                        }
                        break;
                    }
                }
            }
        }

        event.setCancelled(true);
    }
}