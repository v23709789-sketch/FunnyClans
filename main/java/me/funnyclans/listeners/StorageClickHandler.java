package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.ClanStorageGUIHolder;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class StorageClickHandler {

    private final FunnyClans plugin;

    public StorageClickHandler(FunnyClans plugin) {
        this.plugin = plugin;
    }

    public void handle(InventoryClickEvent event, Player player, YamlConfiguration config) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

        if (clan == null) {
            event.setCancelled(true);
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        Inventory clickedInv = event.getClickedInventory();
        Inventory topInv = event.getView().getTopInventory();

        if (clickedInv != null && clickedInv.equals(topInv)) {
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem != null && clickedItem.getType() != Material.AIR) {
                ItemMeta meta = clickedItem.getItemMeta();
                if (meta != null && meta.getDisplayName() != null) {
                    String itemName = meta.getDisplayName();
                    String strippedItemName = ColorUtils.stripColor(itemName);

                    ConfigurationSection itemsSection = config.getConfigurationSection("items");
                    if (itemsSection != null) {
                        for (String itemKey : itemsSection.getKeys(false)) {
                            ConfigurationSection itemConfig = itemsSection.getConfigurationSection(itemKey);
                            if (itemConfig != null && (itemConfig.isSet("display_name") || itemConfig.isSet("item.display-name"))) {
                                String displayName = itemConfig.getString("display_name",
                                        itemConfig.getString("item.display-name", ""));
                                if (!displayName.isEmpty()) {
                                    String processedDisplayName = ColorUtils.colorize(displayName);
                                    String strippedDisplayName = ColorUtils.stripColor(processedDisplayName);

                                    if (strippedItemName.equals(strippedDisplayName)) {
                                        if (itemConfig.contains("action")) {
                                            new MenuClickHandler(plugin).performAction(itemConfig, player, event, "storage");
                                            event.setCancelled(true);
                                        }
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            int clickedSlot = event.getSlot();
            int unlockedSlots = plugin.getConfigManager().getStorageSlots(clan.getLevel());

            if (clickedSlot < 0 || clickedSlot >= unlockedSlots) {
                event.setCancelled(true);
                plugin.sendPrefixedErrorMessage(player, "storage-slot-locked");
                return;
            }

            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) return;

                Inventory currentTopInv = player.getOpenInventory().getTopInventory();
                if (currentTopInv.getHolder() instanceof ClanStorageGUIHolder holder) {
                    holder.getStorageGUI().saveStorageContents(currentTopInv);
                    holder.getStorageGUI().syncAllViewers();
                }
            });

        } else if (clickedInv != null && clickedInv.equals(player.getInventory())) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) return;

                Inventory currentTopInv = player.getOpenInventory().getTopInventory();
                if (currentTopInv.getHolder() instanceof ClanStorageGUIHolder holder) {
                    holder.getStorageGUI().saveStorageContents(currentTopInv);
                    holder.getStorageGUI().syncAllViewers();
                }
            });
        }
    }
}