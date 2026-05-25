package me.funnyclans.gui;

import me.funnyclans.data.ClanData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class PlayerManageGUIHolder implements InventoryHolder {

    private final Player viewer;
    private final UUID targetUUID;
    private final ClanData clan;
    private Inventory inventory;

    public PlayerManageGUIHolder(Player viewer, UUID targetUUID, ClanData clan) {
        this.viewer = viewer;
        this.targetUUID = targetUUID;
        this.clan = clan;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Player getViewer() {
        return viewer;
    }

    public UUID getTargetUUID() {
        return targetUUID;
    }

    public ClanData getClan() {
        return clan;
    }
}