package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.PlayerManageGUI;
import me.funnyclans.gui.PlayerManageGUIHolder;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class PlayerManageClickHandler {

    private final FunnyClans plugin;
    private final MenuClickHandler menuClickHandler;

    public PlayerManageClickHandler(FunnyClans plugin) {
        this.plugin = plugin;
        this.menuClickHandler = new MenuClickHandler(plugin);
    }

    public void handle(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        PlayerManageGUIHolder holder = (PlayerManageGUIHolder) event.getInventory().getHolder();
        ClanData clan = holder.getClan();
        UUID targetUUID = holder.getTargetUUID();

        if (clan == null) return;

        if (!clan.hasPlayerPermission(player.getUniqueId().toString(), "setrank")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        ItemMeta meta = clickedItem.getItemMeta();
        if (meta == null || meta.getDisplayName() == null) return;

        String displayName = ColorUtils.stripColor(meta.getDisplayName());

        YamlConfiguration config = plugin.getMenuManager().getMenuConfig("player-manage");
        if (config == null) return;

        ConfigurationSection itemsSection = config.getConfigurationSection("items");
        if (itemsSection == null) return;

        for (String itemKey : itemsSection.getKeys(false)) {
            ConfigurationSection itemConfig = itemsSection.getConfigurationSection(itemKey);
            if (itemConfig == null) continue;

            String configDisplayName = null;
            if (itemConfig.contains("item")) {
                configDisplayName = itemConfig.getString("item.display-name", "");
            } else {
                configDisplayName = itemConfig.getString("display_name", "");
            }

            if (configDisplayName.isEmpty()) continue;

            String strippedConfigName = ColorUtils.stripColor(ColorUtils.colorize(configDisplayName));
            if (displayName.equals(strippedConfigName)) {
                if (itemConfig.contains("action")) {
                    menuClickHandler.performAction(itemConfig, player, event, "player-manage");
                    return;
                }

                if (itemConfig.isSet("permission")) {
                    String permKey = itemConfig.getString("permission");

                    if (targetUUID.toString().equals(clan.getOwnerId())) {
                        plugin.sendPrefixedErrorMessage(player, "rank-owner");
                        return;
                    }

                    boolean currentValue = clan.hasPlayerPermission(targetUUID.toString(), permKey);
                    clan.setPlayerPermission(targetUUID.toString(), permKey, !currentValue);
                    plugin.getDatabaseManager().saveClan(clan);

                    PlayerManageGUI manageGUI = new PlayerManageGUI(plugin, clan, targetUUID);
                    manageGUI.open(player);
                }
                return;
            }
        }
    }
}