package me.funnyclans.gui;

import me.funnyclans.data.ClanData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class GlowGUIHolder implements InventoryHolder {
    private final Player player;
    public Inventory inventory;
    private final ClanData clan;
    private final GlowGUI glowGUI;

    public GlowGUIHolder(Player player, Inventory inventory, ClanData clan, GlowGUI glowGUI) {
        this.player = player;
        this.inventory = inventory;
        this.clan = clan;
        this.glowGUI = glowGUI;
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

    public GlowGUI getGlowGUI() {
        return glowGUI;
    }
}