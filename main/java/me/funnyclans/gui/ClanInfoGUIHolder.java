package me.funnyclans.gui;

import me.funnyclans.data.ClanData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class ClanInfoGUIHolder implements InventoryHolder {

    private final Player player;
    private final Inventory inventory;
    private final ClanData clan;

    public ClanInfoGUIHolder(Player player, Inventory inventory, ClanData clan) {
        this.player = player;
        this.inventory = inventory;
        this.clan = clan;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public Player getPlayer() {
        return player;
    }

    public ClanData getClan() {
        return clan;
    }
}