package me.funnyclans.data;

import org.bukkit.inventory.ItemStack;

import java.util.Arrays;

public class InventoryData {

    private ItemStack[] items;

    public InventoryData(ItemStack[] items) {
        this.items = items;
    }

    public ItemStack[] getItems() {
        return items;
    }

    public void setItems(ItemStack[] items) {
        this.items = items;
    }

    @Override
    public String toString() {
        return "InventoryData{" +
                "items=" + Arrays.toString(items) +
                '}';
    }
}