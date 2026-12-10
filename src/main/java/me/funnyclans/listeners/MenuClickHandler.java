package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.*;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;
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

            case "open_member_glow": {
                Inventory topInv = event.getInventory();
                if (topInv.getHolder() instanceof ClanMenuGUIHolder holder) {
                    UUID targetUUID = holder.getTargetUUID();
                    if (targetUUID == null) return;
                    ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                    String memberName = holder.getTargetName();
                    ClanMenuGUI memberGlowGUI = new ClanMenuGUI(plugin);
                    memberGlowGUI.open(player, "member-glow", targetUUID.toString(), memberName);
                }
                event.setCancelled(true);
                break;
            }

            case "set_member_glow_color": {
                Inventory topInv = event.getInventory();
                if (topInv.getHolder() instanceof PlayerManageGUIHolder holder) {
                    UUID targetUUID = holder.getTargetUUID();
                    ClanData clan = holder.getClan();
                    String colorValue = actionSection.getString("value", "NONE");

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

                    player.closeInventory();
                }
                event.setCancelled(true);
                break;
            }

            case "buy_item": {
                ClanData shopClan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                if (shopClan == null) {
                    plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                    event.setCancelled(true);
                    return;
                }

                if (!plugin.hasClanPermission(shopClan, player.getUniqueId().toString(), "shop")) {
                    plugin.sendPrefixedErrorMessage(player, "no-permission");
                    event.setCancelled(true);
                    return;
                }

                int price = actionSection.getInt("price", 0);
                if (shopClan.getPoints() < price) {
                    plugin.sendPrefixedErrorMessage(player, "clan-shop-not-enough-points",
                            "{price}", String.valueOf(price),
                            "{points}", String.valueOf(shopClan.getPoints()));
                    event.setCancelled(true);
                    return;
                }

                String itemName = actionSection.getString("item", "STONE");
                Material itemMaterial = Material.getMaterial(itemName.toUpperCase());
                if (itemMaterial == null) itemMaterial = Material.STONE;

                int amount = actionSection.getInt("amount", 1);

                ItemStack boughtItem = new ItemStack(itemMaterial, amount);
                player.getInventory().addItem(boughtItem);

                shopClan.addPoints(-price);
                plugin.getDatabaseManager().saveClan(shopClan);

                plugin.sendPrefixedMessage(player, "clan-shop-buy-success",
                        "{item}", itemName,
                        "{price}", String.valueOf(price));
                event.setCancelled(true);
                break;
            }

            case "buy_exp": {
                ClanData expClan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                if (expClan == null) {
                    plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                    event.setCancelled(true);
                    return;
                }

                if (!plugin.hasClanPermission(expClan, player.getUniqueId().toString(), "shop")) {
                    plugin.sendPrefixedErrorMessage(player, "no-permission");
                    event.setCancelled(true);
                    return;
                }

                int expPrice = actionSection.getInt("price", 0);
                if (expClan.getPoints() < expPrice) {
                    plugin.sendPrefixedErrorMessage(player, "clan-shop-not-enough-points",
                            "{price}", String.valueOf(expPrice),
                            "{points}", String.valueOf(expClan.getPoints()));
                    event.setCancelled(true);
                    return;
                }

                int levels = actionSection.getInt("levels", 1);
                player.giveExpLevels(levels);

                expClan.addPoints(-expPrice);
                plugin.getDatabaseManager().saveClan(expClan);

                plugin.sendPrefixedMessage(player, "clan-shop-buy-success",
                        "{item}", "Опыт (" + levels + " ур.)",
                        "{price}", String.valueOf(expPrice));
                event.setCancelled(true);
                break;
            }

            case "buy_with_requirements": {
                ClanData shopClan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                if (shopClan == null) {
                    plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                    event.setCancelled(true);
                    return;
                }

                if (!plugin.hasClanPermission(shopClan, player.getUniqueId().toString(), "shop")) {
                    plugin.sendPrefixedErrorMessage(player, "no-permission");
                    event.setCancelled(true);
                    return;
                }

                int price = actionSection.getInt("price", 0);

                ConfigurationSection requirementsSection = actionSection.getConfigurationSection("requirements");
                boolean requirementsMet = true;
                boolean useGPoints = false;

                if (requirementsSection != null) {
                    for (String reqKey : requirementsSection.getKeys(false)) {
                        ConfigurationSection req = requirementsSection.getConfigurationSection(reqKey);
                        if (req == null) continue;

                        String type = req.getString("type", ">=");
                        String input = req.getString("input", "");
                        int output = req.getInt("output", 0);

                        int currentValue = 0;
                        if (input.contains("funnyclans_clan_points")) {
                            currentValue = shopClan.getPoints();
                        } else if (input.contains("funnyclans_gpoints")) {
                            currentValue = shopClan.getGPoints();
                            useGPoints = true;
                        }

                        requirementsMet = switch (type) {
                            case ">=" -> currentValue >= output;
                            case "<=" -> currentValue <= output;
                            case "==" -> currentValue == output;
                            case ">" -> currentValue > output;
                            case "<" -> currentValue < output;
                            default -> false;
                        };

                        if (!requirementsMet) break;
                    }
                }

                if (!requirementsMet) {
                    List<String> denyCommands = actionSection.getStringList("deny_commands");
                    for (String cmd : denyCommands) {
                        executeCustomCommand(cmd, player);
                    }
                    event.setCancelled(true);
                    return;
                }

                if (useGPoints) {
                    shopClan.addGPoints(-price);
                } else {
                    shopClan.addPoints(-price);
                }
                plugin.getDatabaseManager().saveClan(shopClan);

                List<String> successCommands = actionSection.getStringList("success_commands");
                for (String cmd : successCommands) {
                    executeCustomCommand(cmd, player);
                }

                player.updateInventory();
                event.setCancelled(true);
                break;
            }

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
                    String colorDisplayName = plugin.getGlowManager().getColorDisplayName(currentColor);
                    toggleClan.setGlowColor("NONE");
                    plugin.getDatabaseManager().saveClan(toggleClan);
                    plugin.getGlowManager().removeGlowFromClan(toggleClan);
                    plugin.sendPrefixedMessage(player, "glow-disabled", "{color}", colorDisplayName);
                } else {
                    String colorToSet = toggleClan.getLastGlowColor();
                    if (colorToSet == null || colorToSet.equalsIgnoreCase("NONE")) {
                        colorToSet = "RED";
                    }
                    toggleClan.setGlowColor(colorToSet);
                    toggleClan.setLastGlowColor(colorToSet);
                    plugin.getDatabaseManager().saveClan(toggleClan);
                    plugin.getGlowManager().applyGlowToClan(toggleClan);
                    String colorDisplayName = plugin.getGlowManager().getColorDisplayName(colorToSet);
                    plugin.sendPrefixedMessage(player, "glow-enabled", "{color}", colorDisplayName);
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

    private void executeCustomCommand(String command, Player player) {
        command = command.replace("%player_name%", player.getName());

        if (command.startsWith("[message] ")) {
            String message = command.substring("[message] ".length());
            player.sendMessage(ColorUtils.colorize(message));
        } else if (command.startsWith("[console] ")) {
            String consoleCmd = command.substring("[console] ".length());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), consoleCmd);
        } else if (command.startsWith("[player] ")) {
            String playerCmd = command.substring("[player] ".length());
            player.performCommand(playerCmd);
        } else if (command.equals("[close]")) {
            player.closeInventory();
        } else if (command.startsWith("[sound] ")) {
            String[] soundArgs = command.substring("[sound] ".length()).split(" ");
            if (soundArgs.length >= 1) {
                try {
                    Sound sound = Sound.valueOf(soundArgs[0]);
                    float volume = soundArgs.length >= 2 ? Float.parseFloat(soundArgs[1]) : 1.0f;
                    float pitch = soundArgs.length >= 3 ? Float.parseFloat(soundArgs[2]) : 1.0f;
                    player.playSound(player.getLocation(), sound, volume, pitch);
                } catch (IllegalArgumentException ignored) {}
            }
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
            case "shop":
                ClanData shopClan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                if (shopClan == null) {
                    plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                    return;
                }
                ClanMenuGUI shopGUI = new ClanMenuGUI(plugin);
                shopGUI.open(player, "shop");
                break;
            case "player-glow":
                ClanData pgClan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                if (pgClan == null) {
                    plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                    return;
                }
                ClanMenuGUI playerGlowGUI = new ClanMenuGUI(plugin);
                playerGlowGUI.open(player, "player-glow");
                break;
            default:
                ClanMenuGUI customGUI = new ClanMenuGUI(plugin);
                customGUI.open(player, menuName);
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

        broadcastToClanMembers(clan,
                "{player}", player.getName(),
                "{clan}", clan.getClanName(),
                "{level}", String.valueOf(newLevel));
    }

    private void broadcastToClanMembers(ClanData clan, String... replacements) {
        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null && member.isOnline()) {
                plugin.sendPrefixedMessage(member, "clan-level-upgraded-broadcast", replacements);
            }
        }
    }
}