package me.funnyclans.gui;

import me.funnyclans.data.ClanData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class ClanStorageGUIHolder implements InventoryHolder {

    private final Player player;
    private Inventory inventory;
    private final ClanStorageGUI storageGUI;
    private final ClanData clan;

    public ClanStorageGUIHolder(Player player, Inventory inventory, ClanStorageGUI storageGUI, ClanData clan) {
        this.player = player;
        this.inventory = inventory;
        this.storageGUI = storageGUI;
        this.clan = clan;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Player getPlayer() {
        return player;
    }

    public ClanData getClan() {
        return clan;
    }

    public ClanStorageGUI getStorageGUI() {
        return storageGUI;
    }
}