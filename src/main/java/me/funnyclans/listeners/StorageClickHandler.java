package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.ClanStorageGUIHolder;
import me.funnyclans.utils.ColorUtils;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class StorageClickHandler {

    private final FunnyClans plugin;
    private final LegacyComponentSerializer legacySerializer = LegacyComponentSerializer.legacySection();

    private static final Map<UUID, Long> clickCooldowns = new HashMap<>();
    private static final Map<String, Object> clanLocks = new HashMap<>();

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

        if (!(topInv.getHolder() instanceof ClanStorageGUIHolder holder)) {
            return;
        }

        if (!holder.getClan().getClanName().equalsIgnoreCase(clan.getClanName())) {
            event.setCancelled(true);
            return;
        }

        String lockKey = clan.getClanName().toLowerCase();
        int unlockedSlots = plugin.getConfigManager().getStorageSlots(clan.getLevel());

        synchronized (getClanLock(lockKey)) {
            long now = System.currentTimeMillis();
            Long lastClick = clickCooldowns.get(player.getUniqueId());

            if (lastClick != null && now - lastClick < 50) {
                event.setCancelled(true);
                return;
            }
            clickCooldowns.put(player.getUniqueId(), now);

            if (clickedInv != null && clickedInv.equals(topInv)) {
                ItemStack clickedItem = event.getCurrentItem();
                if (clickedItem != null && clickedItem.getType() != Material.AIR) {
                    ItemMeta meta = clickedItem.getItemMeta();
                    if (meta != null && meta.hasDisplayName() && meta.displayName() != null) {
                        String itemName = legacySerializer.serialize(Objects.requireNonNull(meta.displayName()));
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

                if (clickedSlot < 0 || clickedSlot >= unlockedSlots) {
                    event.setCancelled(true);
                    plugin.sendPrefixedErrorMessage(player, "storage-slot-locked");
                    return;
                }

                handleSlotTransfer(event, topInv, unlockedSlots, clan);
            } else if (clickedInv != null && clickedInv.equals(player.getInventory())) {
                handlePlayerToStorage(event, topInv, unlockedSlots, clan);
            }
        }
    }

    private void handleSlotTransfer(InventoryClickEvent event, Inventory topInv, int unlockedSlots, ClanData clan) {
        event.setCancelled(true);

        ItemStack current = event.getCurrentItem();
        ItemStack cursor = event.getCursor();
        Player player = (Player) event.getWhoClicked();

        if (event.isShiftClick()) {
            if (current == null || current.getType() == Material.AIR) return;

            ItemStack toMove = current.clone();
            ItemStack remaining = addToPlayerInventory(player, toMove);
            topInv.setItem(event.getSlot(), remaining);

            ItemStack[] storageItems = new ItemStack[unlockedSlots];
            for (int i = 0; i < unlockedSlots; i++) {
                storageItems[i] = topInv.getItem(i);
            }
            clan.getInventoryData().setItems(storageItems);
            plugin.getDatabaseManager().saveClan(clan);
            return;
        }

        if (cursor != null && cursor.getType() != Material.AIR) {
            if (current == null || current.getType() == Material.AIR) {
                topInv.setItem(event.getSlot(), cursor.clone());
                player.setItemOnCursor(null);
            } else if (current.isSimilar(cursor)) {
                int maxStack = current.getMaxStackSize();
                int total = current.getAmount() + cursor.getAmount();
                if (total <= maxStack) {
                    ItemStack merged = current.clone();
                    merged.setAmount(total);
                    topInv.setItem(event.getSlot(), merged);
                    player.setItemOnCursor(null);
                } else {
                    ItemStack newCurrent = current.clone();
                    newCurrent.setAmount(maxStack);
                    topInv.setItem(event.getSlot(), newCurrent);

                    ItemStack newCursor = cursor.clone();
                    newCursor.setAmount(total - maxStack);
                    player.setItemOnCursor(newCursor);
                }
            } else {
                topInv.setItem(event.getSlot(), cursor.clone());
                player.setItemOnCursor(current.clone());
            }
        } else {
            if (current == null || current.getType() == Material.AIR) return;

            player.setItemOnCursor(current.clone());
            topInv.setItem(event.getSlot(), null);
        }

        ItemStack[] storageItems = new ItemStack[unlockedSlots];
        for (int i = 0; i < unlockedSlots; i++) {
            storageItems[i] = topInv.getItem(i);
        }
        clan.getInventoryData().setItems(storageItems);
        plugin.getDatabaseManager().saveClan(clan);

        syncViewers(clan, topInv);
    }

    private void handlePlayerToStorage(InventoryClickEvent event, Inventory topInv, int unlockedSlots, ClanData clan) {
        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();
        ItemStack current = event.getCurrentItem();

        if (current == null || current.getType() == Material.AIR) return;

        if (event.isShiftClick()) {
            ItemStack toMove = current.clone();
            ItemStack remaining = addToStorage(topInv, toMove, unlockedSlots);
            player.getInventory().setItem(event.getSlot(), remaining);

            ItemStack[] storageItems = new ItemStack[unlockedSlots];
            for (int i = 0; i < unlockedSlots; i++) {
                storageItems[i] = topInv.getItem(i);
            }
            clan.getInventoryData().setItems(storageItems);
            plugin.getDatabaseManager().saveClan(clan);
            syncViewers(clan, topInv);
        }
    }

    private ItemStack addToPlayerInventory(Player player, ItemStack item) {
        ItemStack remaining = item.clone();
        for (int i = 0; i < player.getInventory().getStorageContents().length; i++) {
            ItemStack slot = player.getInventory().getItem(i);
            if (slot == null || slot.getType() == Material.AIR) {
                player.getInventory().setItem(i, remaining);
                return null;
            }
            if (slot.isSimilar(remaining)) {
                int maxStack = slot.getMaxStackSize();
                int space = maxStack - slot.getAmount();
                if (space > 0) {
                    int toAdd = Math.min(space, remaining.getAmount());
                    slot.setAmount(slot.getAmount() + toAdd);
                    remaining.setAmount(remaining.getAmount() - toAdd);
                    if (remaining.getAmount() <= 0) return null;
                }
            }
        }
        return remaining.getAmount() > 0 ? remaining : null;
    }

    private ItemStack addToStorage(Inventory topInv, ItemStack item, int unlockedSlots) {
        ItemStack remaining = item.clone();
        for (int i = 0; i < unlockedSlots; i++) {
            ItemStack slot = topInv.getItem(i);
            if (slot == null || slot.getType() == Material.AIR) {
                topInv.setItem(i, remaining);
                return null;
            }
            if (slot.isSimilar(remaining)) {
                int maxStack = slot.getMaxStackSize();
                int space = maxStack - slot.getAmount();
                if (space > 0) {
                    int toAdd = Math.min(space, remaining.getAmount());
                    slot.setAmount(slot.getAmount() + toAdd);
                    remaining.setAmount(remaining.getAmount() - toAdd);
                    if (remaining.getAmount() <= 0) return null;
                }
            }
        }
        return remaining.getAmount() > 0 ? remaining : null;
    }

    private void syncViewers(ClanData clan, Inventory topInv) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            Inventory openInv = viewer.getOpenInventory().getTopInventory();
            if (openInv.getHolder() instanceof ClanStorageGUIHolder h
                    && h.getClan().getClanName().equalsIgnoreCase(clan.getClanName())) {
                for (int i = 0; i < topInv.getSize(); i++) {
                    openInv.setItem(i, topInv.getItem(i));
                }
                viewer.updateInventory();
            }
        }
    }

    private Object getClanLock(String key) {
        synchronized (clanLocks) {
            return clanLocks.computeIfAbsent(key, k -> new Object());
        }
    }
}