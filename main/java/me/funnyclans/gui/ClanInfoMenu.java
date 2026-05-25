package me.funnyclans.gui;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ClanInfoMenu {

    private final FunnyClans plugin;
    private final YamlConfiguration config;
    private final String menuTitleString;
    private final int size;

    public ClanInfoMenu(FunnyClans plugin) {
        this.plugin = plugin;
        this.config = plugin.getMenuManager().getMenuConfig("clan-info");
        if (this.config == null) {
            plugin.getLogger().severe("Configuration 'clan-info' not found in MenuManager!");
        }
        this.menuTitleString = ColorUtils.colorize(config.getString("menu-title", "&aИнформация о клане"));
        this.size = config.getInt("size", 27);
    }

    public void open(Player player) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        ClanInfoGUIHolder holder = new ClanInfoGUIHolder(player, null, clan);
        Inventory inventory = Bukkit.createInventory(holder, size, Component.text(menuTitleString));
        loadItems(inventory, clan);
        player.openInventory(inventory);
    }

    private void loadItems(Inventory inventory, ClanData clan) {
        ConfigurationSection itemsSection = config.getConfigurationSection("items");

        if (itemsSection != null) {
            for (String key : itemsSection.getKeys(false)) {
                ConfigurationSection itemConfig = itemsSection.getConfigurationSection(key);
                if (itemConfig != null) {
                    if (itemConfig.contains("item")) {
                        if (itemConfig.isSet("start-slot")) {
                            handleMemberItemsOldStructure(itemConfig, inventory, clan);
                        } else {
                            createAndPlaceItemOldStructure(itemConfig, inventory, clan);
                        }
                    } else {
                        if (itemConfig.isSet("start-slot")) {
                            handleMemberItemsNewStructure(itemConfig, inventory, clan);
                        } else {
                            createAndPlaceItemsNewStructure(itemConfig, inventory, clan);
                        }
                    }
                } else {
                    plugin.getLogger().warning("Invalid item config for " + key + " in clan-info.yml");
                }
            }
        }
    }

    private void handleMemberItemsOldStructure(ConfigurationSection itemConfig, Inventory inventory, ClanData clan) {
        ConfigurationSection itemSection = itemConfig.getConfigurationSection("item");
        if (itemSection == null) return;

        List<String> members = clan.getMembers();

        if (itemConfig.isSet("start-slot")) {
            int startSlot = itemConfig.getInt("start-slot", -1);
            if (startSlot >= 0 && startSlot < inventory.getSize()) {
                for (int i = 0; i < members.size(); i++) {
                    int currentSlot = startSlot + i;
                    if (currentSlot < inventory.getSize()) {
                        ItemStack memberItem = createItemStackForMemberOldStructure(itemConfig, clan, i);
                        inventory.setItem(currentSlot, memberItem);
                    } else {
                        plugin.getLogger().warning("Not enough space to display all members in clan-info.yml");
                        break;
                    }
                }
            }
        }
    }

    private void handleMemberItemsNewStructure(ConfigurationSection itemConfig, Inventory inventory, ClanData clan) {
        List<String> members = clan.getMembers();

        if (itemConfig.isSet("start-slot")) {
            int startSlot = itemConfig.getInt("start-slot", -1);
            if (startSlot >= 0 && startSlot < inventory.getSize()) {
                for (int i = 0; i < members.size(); i++) {
                    int currentSlot = startSlot + i;
                    if (currentSlot < inventory.getSize()) {
                        ItemStack memberItem = createItemStackForMemberNewStructure(itemConfig, clan, i);
                        inventory.setItem(currentSlot, memberItem);
                    } else {
                        plugin.getLogger().warning("Not enough space to display all members in clan-info.yml");
                        break;
                    }
                }
            }
        }
    }

    private ItemStack createItemStackForMemberOldStructure(ConfigurationSection itemConfig, ClanData clan, int memberIndex) {
        ConfigurationSection itemSection = itemConfig.getConfigurationSection("item");
        if (itemSection == null) return new ItemStack(Material.PLAYER_HEAD);

        String materialString = itemSection.getString("material", "PLAYER_HEAD").toUpperCase();
        Material material = Material.valueOf(materialString);
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta instanceof SkullMeta) {
            SkullMeta skullMeta = (SkullMeta) meta;
            List<String> members = clan.getMembers();

            if (memberIndex >= 0 && memberIndex < members.size()) {
                try {
                    UUID memberId = UUID.fromString(members.get(memberIndex));
                    Player member = Bukkit.getPlayer(memberId);

                    if (member != null && member.isOnline()) {
                        skullMeta.setOwningPlayer(member);
                    } else {
                        skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(memberId));
                    }

                    String displayNameRaw = "&f{member_name}";
                    String displayNameProcessed = replacePlaceholdersForMember(displayNameRaw, clan, memberIndex);
                    meta.setDisplayName(ColorUtils.colorize(displayNameProcessed));

                    List<String> statusLore = new ArrayList<>();
                    if (itemConfig.isSet("online-status")) {
                        ConfigurationSection statusSection = itemConfig.getConfigurationSection("online-status");
                        if (statusSection != null) {
                            String status = (member != null && member.isOnline()) ? statusSection.getString("online", "&aВ сети") : statusSection.getString("offline", "&cНе в сети");
                            statusLore.add(ColorUtils.colorize(status));
                        }
                    }

                    ConfigurationSection membersSection = config.getConfigurationSection("items.members");
                    List<String> configLore = null;
                    if (membersSection != null) {
                        configLore = membersSection.getStringList("lore");
                    }

                    List<String> finalLore = new ArrayList<>();
                    if (configLore != null && !configLore.isEmpty()) {
                        for (String line : configLore) {
                            finalLore.add(ColorUtils.colorize(line));
                        }
                    }
                    finalLore.addAll(statusLore);
                    meta.setLore(finalLore);

                    item.setItemMeta(skullMeta);

                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid UUID for member at index " + memberIndex);
                }
            }
        }
        return item;
    }

    private ItemStack createItemStackForMemberNewStructure(ConfigurationSection itemConfig, ClanData clan, int memberIndex) {
        String materialString = itemConfig.getString("material", "PLAYER_HEAD").toUpperCase();
        Material material = Material.valueOf(materialString);
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta instanceof SkullMeta) {
            SkullMeta skullMeta = (SkullMeta) meta;
            List<String> members = clan.getMembers();

            if (memberIndex >= 0 && memberIndex < members.size()) {
                try {
                    UUID memberId = UUID.fromString(members.get(memberIndex));
                    Player member = Bukkit.getPlayer(memberId);

                    if (member != null && member.isOnline()) {
                        skullMeta.setOwningPlayer(member);
                    } else {
                        skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(memberId));
                    }

                    String displayNameRaw = itemConfig.getString("display_name", "&f{member_name}");
                    String displayNameProcessed = replacePlaceholdersForMember(displayNameRaw, clan, memberIndex);
                    meta.setDisplayName(ColorUtils.colorize(displayNameProcessed));

                    List<String> statusLore = new ArrayList<>();
                    if (itemConfig.isSet("online-status")) {
                        ConfigurationSection statusSection = itemConfig.getConfigurationSection("online-status");
                        if (statusSection != null) {
                            String status = (member != null && member.isOnline()) ? statusSection.getString("online", "&aВ сети") : statusSection.getString("offline", "&cНе в сети");
                            statusLore.add(ColorUtils.colorize(status));
                        }
                    }

                    ConfigurationSection membersSection = config.getConfigurationSection("items.members");
                    List<String> configLore = null;
                    if (membersSection != null) {
                        configLore = membersSection.getStringList("lore");
                    }

                    List<String> finalLore = new ArrayList<>();
                    if (configLore != null && !configLore.isEmpty()) {
                        for (String line : configLore) {
                            finalLore.add(ColorUtils.colorize(line));
                        }
                    }
                    finalLore.addAll(statusLore);
                    meta.setLore(finalLore);

                    item.setItemMeta(skullMeta);

                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid UUID for member at index " + memberIndex);
                }
            }
        }
        return item;
    }

    private void createAndPlaceItemOldStructure(ConfigurationSection itemConfig, Inventory inventory, ClanData clan) {
        ConfigurationSection itemSection = itemConfig.getConfigurationSection("item");
        if (itemSection == null) return;

        String materialString = itemSection.getString("material", "STONE").toUpperCase();
        Material material;
        try {
            material = Material.valueOf(materialString);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid material: " + materialString + " for item in clan-info.yml. Using STONE instead.");
            material = Material.STONE;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            String displayNameRaw = itemSection.getString("display-name", "");
            String processedDisplayName = replacePlaceholders(displayNameRaw, clan);
            meta.setDisplayName(ColorUtils.colorize(processedDisplayName));

            List<String> loreRaw = itemSection.getStringList("lore");
            if (loreRaw != null && !loreRaw.isEmpty()) {
                List<String> coloredLore = loreRaw.stream()
                        .map(line -> replacePlaceholders(line, clan))
                        .map(ColorUtils::colorize)
                        .collect(Collectors.toList());
                meta.setLore(coloredLore);
            }

            if (material == Material.PLAYER_HEAD && itemSection.isSet("member")) {
                int memberIndex = itemSection.getInt("member", 0);
                List<String> members = clan.getMembers();
                if (memberIndex >= 0 && memberIndex < members.size()) {
                    try {
                        UUID memberId = UUID.fromString(members.get(memberIndex));
                        Player member = Bukkit.getPlayer(memberId);

                        SkullMeta skullMeta = (SkullMeta) meta;
                        if (member != null && member.isOnline()) {
                            skullMeta.setOwningPlayer(member);
                        } else {
                            skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(memberId));
                        }
                        item.setItemMeta(skullMeta);
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("Invalid UUID in clan-info.yml for member index " + memberIndex);
                    }
                }
            }

            item.setItemMeta(meta);
        }

        int slot = itemSection.getInt("slot", -1);
        if (slot >= 0 && slot < inventory.getSize()) {
            inventory.setItem(slot, item);
        }
    }

    private void createAndPlaceItemsNewStructure(ConfigurationSection itemConfig, Inventory inventory, ClanData clan) {
        String materialString = itemConfig.getString("material", "STONE").toUpperCase();
        Material material;
        try {
            material = Material.valueOf(materialString);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid material: " + materialString + " for item in clan-info.yml. Using STONE instead.");
            material = Material.STONE;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            String displayNameRaw = itemConfig.getString("display_name", "");
            String processedDisplayName = replacePlaceholders(displayNameRaw, clan);
            meta.setDisplayName(ColorUtils.colorize(processedDisplayName));

            List<String> loreRaw = itemConfig.getStringList("lore");
            if (loreRaw != null && !loreRaw.isEmpty()) {
                List<String> coloredLore = loreRaw.stream()
                        .map(line -> replacePlaceholders(line, clan))
                        .map(ColorUtils::colorize)
                        .collect(Collectors.toList());
                meta.setLore(coloredLore);
            }

            if (material == Material.PLAYER_HEAD && itemConfig.isSet("member")) {
                int memberIndex = itemConfig.getInt("member", 0);
                List<String> members = clan.getMembers();
                if (memberIndex >= 0 && memberIndex < members.size()) {
                    try {
                        UUID memberId = UUID.fromString(members.get(memberIndex));
                        Player member = Bukkit.getPlayer(memberId);

                        SkullMeta skullMeta = (SkullMeta) meta;
                        if (member != null && member.isOnline()) {
                            skullMeta.setOwningPlayer(member);
                        } else {
                            skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(memberId));
                        }
                        item.setItemMeta(skullMeta);
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("Invalid UUID in clan-info.yml for member index " + memberIndex);
                    }
                }
            }

            item.setItemMeta(meta);
        }

        List<Integer> slots = itemConfig.getIntegerList("slots");
        if (slots != null && !slots.isEmpty()) {
            for (Integer slot : slots) {
                if (slot >= 0 && slot < inventory.getSize()) {
                    inventory.setItem(slot, item);
                }
            }
        } else {
            int singleSlot = itemConfig.getInt("slot", -1);
            if (singleSlot >= 0 && singleSlot < inventory.getSize()) {
                inventory.setItem(singleSlot, item);
            }
        }
    }

    private String replacePlaceholders(String text, ClanData clan) {
        if (clan == null) {
            return text.replace("{clan}", "N/A")
                    .replace("{level}", "N/A")
                    .replace("{points}", "N/A");
        }

        return text.replace("{clan}", clan.getClanName())
                .replace("{level}", String.valueOf(clan.getLevel()))
                .replace("{points}", String.valueOf(clan.getPoints()));
    }

    private String replacePlaceholdersForMember(String text, ClanData clan, int memberIndex) {
        List<String> members = clan.getMembers();
        if (memberIndex >= 0 && memberIndex < members.size()) {
            UUID memberId = UUID.fromString(members.get(memberIndex));
            Player member = Bukkit.getPlayer(memberId);
            String memberName = (member != null) ? member.getName() : Bukkit.getOfflinePlayer(memberId).getName();
            return text.replace("{member_name}", memberName != null ? memberName : "N/A");
        }
        return text;
    }
}