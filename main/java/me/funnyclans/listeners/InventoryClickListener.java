package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.ClanStorageGUIHolder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

public class InventoryClickListener implements Listener {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (event.getClickedInventory() == null) return;

        Inventory clickedInventory = event.getClickedInventory();
        Inventory topInventory = event.getView().getTopInventory();

        if (topInventory.getHolder() instanceof ClanStorageGUIHolder holder) {
            ClanData clan = holder.getClan();
            if (clan == null) return;

            int slot = event.getSlot();
            int unlockedSlots = plugin.getConfigManager().getStorageSlots(clan.getLevel());

            boolean isTopInventory = clickedInventory.equals(topInventory);
            boolean isPlayerInventory = clickedInventory.equals(player.getInventory());

            if (isTopInventory && slot >= 0 && slot >= unlockedSlots && slot < topInventory.getSize()) {
                event.setCancelled(true);
                return;
            }

            if (isTopInventory || isPlayerInventory) {
                if (isTopInventory && slot < 0) {
                    return;
                }

                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (!player.isOnline()) return;

                    Inventory currentTopInventory = player.getOpenInventory().getTopInventory();
                    if (currentTopInventory.getHolder() instanceof ClanStorageGUIHolder currentHolder) {
                        currentHolder.getStorageGUI().saveStorageContents(currentTopInventory);
                        currentHolder.getStorageGUI().syncAllViewers();
                    }
                });
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Inventory topInventory = event.getView().getTopInventory();

        if (topInventory.getHolder() instanceof ClanStorageGUIHolder holder) {
            ClanData clan = holder.getClan();
            if (clan == null) return;

            int unlockedSlots = plugin.getConfigManager().getStorageSlots(clan.getLevel());

            for (int slot : event.getRawSlots()) {
                Inventory slotInventory = event.getView().getInventory(slot);
                if (slotInventory != null && slotInventory.equals(topInventory) && slot >= unlockedSlots) {
                    event.setCancelled(true);
                    return;
                }
            }

            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) return;

                Inventory currentTopInventory = player.getOpenInventory().getTopInventory();
                if (currentTopInventory.getHolder() instanceof ClanStorageGUIHolder currentHolder) {
                    currentHolder.getStorageGUI().saveStorageContents(currentTopInventory);
                    currentHolder.getStorageGUI().syncAllViewers();
                }
            });
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof ClanStorageGUIHolder holder) {
            Inventory inventory = event.getInventory();
            holder.getStorageGUI().saveStorageContents(inventory);
            holder.getStorageGUI().syncAllViewers();
        }
    }
}