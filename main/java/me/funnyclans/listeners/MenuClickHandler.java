package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.*;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import java.util.UUID;

public class MenuClickHandler {

    private final FunnyClans plugin;

    public MenuClickHandler(FunnyClans plugin) {
        this.plugin = plugin;
    }

    public void performAction(ConfigurationSection itemConfig, Player player, InventoryClickEvent event, String menuId) {
        ConfigurationSection actionSection = itemConfig.getConfigurationSection("action");
        if (actionSection == null) return;

        String actionType = actionSection.getString("type");
        if (actionType == null) return;

        boolean requiresPermission = actionSection.getBoolean("requires-permission", false);
        String permission = actionSection.getString("permission", "");

        if (requiresPermission && !player.hasPermission(permission)) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            event.setCancelled(true);
            return;
        }

        switch (actionType.toLowerCase()) {
            case "open_menu":
                String menuValue = actionSection.getString("value");
                if (menuValue != null) {
                    if ("storage".equals(menuValue) && !plugin.getConfigManager().isStorageEnabled()) {
                        plugin.sendPrefixedErrorMessage(player, "storage-disabled");
                        event.setCancelled(true);
                        return;
                    }
                    openMenu(player, menuValue);
                }
                event.setCancelled(true);
                break;
            case "run_command":
                String commandValue = actionSection.getString("value");
                if (commandValue != null) {
                    player.closeInventory();
                    player.performCommand(commandValue);
                }
                event.setCancelled(true);
                break;
            case "close_inventory":
                player.closeInventory();
                event.setCancelled(true);
                break;
            case "upgrade_clan":
                upgradeClan(player);
                event.setCancelled(true);
                break;
            case "set_glow_color":
                String glowColorValue = actionSection.getString("value", "NONE");
                if (glowColorValue != null) {
                    ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                    if (clan == null) {
                        plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                        event.setCancelled(true);
                        return;
                    }
                    if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "glow")) {
                        plugin.sendPrefixedErrorMessage(player, "no-permission");
                        event.setCancelled(true);
                        return;
                    }

                    if (!glowColorValue.equalsIgnoreCase("NONE")) {
                        clan.setLastGlowColor(glowColorValue);
                    }

                    plugin.getGlowManager().handleGlowSelection(player, glowColorValue);
                    String colorDisplayName = plugin.getGlowManager().getColorDisplayName(glowColorValue);
                    plugin.sendPrefixedMessage(player, "glow-color-set", "{color}", colorDisplayName);

                    Inventory inv = event.getInventory();
                    GlowGUI gui = new GlowGUI(plugin);
                    gui.loadItems(inv, clan);
                    player.updateInventory();
                }
                event.setCancelled(true);
                break;

            case "toggle_glow":
                ClanData toggleClan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                if (toggleClan == null) {
                    plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                    event.setCancelled(true);
                    return;
                }

                if (!plugin.hasClanPermission(toggleClan, player.getUniqueId().toString(), "glow")) {
                    plugin.sendPrefixedErrorMessage(player, "no-permission");
                    event.setCancelled(true);
                    return;
                }

                String currentColor = toggleClan.getGlowColor();
                boolean isEnabled = currentColor != null && !currentColor.equalsIgnoreCase("NONE");

                if (isEnabled) {
                    toggleClan.setGlowColor("NONE");
                    plugin.getDatabaseManager().saveClan(toggleClan);
                    plugin.getGlowManager().removeGlowFromClan(toggleClan);

                    String colorName = plugin.getGlowManager().getColorDisplayName(currentColor);
                    plugin.sendPrefixedMessage(player, "glow-disabled", "{color}", colorName);
                } else {
                    String colorToSet = toggleClan.getLastGlowColor();
                    toggleClan.setGlowColor(colorToSet);
                    plugin.getDatabaseManager().saveClan(toggleClan);
                    plugin.getGlowManager().applyGlowToClan(toggleClan);

                    String colorName = plugin.getGlowManager().getColorDisplayName(colorToSet);
                    plugin.sendPrefixedMessage(player, "glow-enabled", "{color}", colorName);
                }

                Inventory toggleInv = event.getInventory();
                GlowGUI toggleGui = new GlowGUI(plugin);
                toggleGui.loadItems(toggleInv, toggleClan);
                player.updateInventory();
                event.setCancelled(true);
                break;

            default:
                plugin.getLogger().warning("Unknown action type: " + actionType + " in menu " + menuId);
                break;
        }
    }

    private void openMenu(Player player, String menuName) {
        switch (menuName.toLowerCase()) {
            case "storage":
                ClanStorageGUI storageGUI = new ClanStorageGUI(plugin, plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString()));
                storageGUI.open(player);
                break;
            case "menu":
                ClanMenuGUI menuGUI = new ClanMenuGUI(plugin);
                menuGUI.open(player);
                break;
            case "clan-info":
                ClanInfoMenu clanInfoMenu = plugin.getClanInfoMenu();
                clanInfoMenu.open(player);
                break;
            case "glow":
                ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                if (clan == null) {
                    plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                    return;
                }
                GlowGUI glowGUI = new GlowGUI(plugin);
                glowGUI.open(player);
                break;
            default:
                plugin.getLogger().warning("Unknown menu name: " + menuName);
                break;
        }
    }

    private void upgradeClan(Player player) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "upgrade")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        int currentLevel = clan.getLevel();
        int maxLevel = plugin.getConfigManager().getMaxClanLevel();
        if (currentLevel >= maxLevel) {
            plugin.sendPrefixedMessage(player, "clan-max-level-reached",
                    "{level}", String.valueOf(maxLevel));
            return;
        }

        int requiredPoints = plugin.getConfigManager().getUpgradePoints(currentLevel);
        int clanPoints = clan.getPoints();
        if (clanPoints < requiredPoints) {
            plugin.sendPrefixedErrorMessage(player, "clan-not-enough-points-upgrade",
                    "{required}", String.valueOf(requiredPoints),
                    "{current}", String.valueOf(clanPoints));
            return;
        }

        clan.setPoints(clanPoints - requiredPoints);
        int newLevel = currentLevel + 1;
        clan.setLevel(newLevel);
        plugin.getDatabaseManager().saveClan(clan);
        player.closeInventory();

        int maxMembers = plugin.getConfigManager().getMaxClanMembers(newLevel);
        int balanceLimit = plugin.getConfigManager().getMaxBalanceCapacity(newLevel);
        int maxBases = plugin.getConfigManager().getMaxBases(newLevel);
        int storageSlots = plugin.getConfigManager().getStorageSlots(newLevel);

        plugin.sendMultilineMessage(player, "clan-level-upgraded",
                "{level}", String.valueOf(newLevel),
                "{cost}", String.valueOf(requiredPoints),
                "{max_members}", String.valueOf(maxMembers),
                "{balance_limit}", String.valueOf(balanceLimit),
                "{max_bases}", String.valueOf(maxBases),
                "{storage_slots}", String.valueOf(storageSlots));

        broadcastToClanMembers(clan, "clan-level-upgraded-broadcast",
                "{player}", player.getName(),
                "{clan}", clan.getClanName(),
                "{level}", String.valueOf(newLevel));
    }

    private void broadcastToClanMembers(ClanData clan, String messageKey, String... replacements) {
        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null && member.isOnline()) {
                plugin.sendPrefixedMessage(member, messageKey, replacements);
            }
        }
    }
}