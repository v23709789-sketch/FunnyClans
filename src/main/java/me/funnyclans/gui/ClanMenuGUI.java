package me.funnyclans.gui;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
import me.funnyclans.utils.PlaceholderUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ClanMenuGUI {

    private final FunnyClans plugin;
    public final YamlConfiguration config;
    public final String title;
    public final int size;

    public ClanMenuGUI(FunnyClans plugin) {
        this.plugin = plugin;
        this.config = plugin.getMenuManager().getMenuConfig("menu");
        if (this.config == null) {
            plugin.getLogger().severe("Configuration 'menu' not found in MenuManager!");
            this.title = "&8Главное Меню Клана";
            this.size = 27;
        } else {
            this.title = config.getString("menu-title", "&8Главное Меню Клана");
            this.size = config.getInt("size", 27);
        }
    }

    public Inventory createInventory(ClanData clan, String menuId, String targetUUID, String targetName) {
        YamlConfiguration menuConfig = plugin.getMenuManager().getMenuConfig(menuId);
        if (menuConfig == null) {
            return createInventory(clan, "menu", null, null);
        }

        String menuTitle = menuConfig.getString("menu-title", "&8Меню")
                .replace("{member_name}", targetName != null ? targetName : "");
        int menuSize = menuConfig.getInt("size", 27);

        Inventory inventory = Bukkit.createInventory(new ClanMenuGUIHolder(null), menuSize, ColorUtils.toComponent(menuTitle));

        if (menuId.equals("quest")) {
            plugin.getQuestManager().checkAndResetQuests(clan);

            List<Integer> questSlots = menuConfig.getIntegerList("quest-slots");
            if (questSlots.isEmpty()) {
                questSlots = List.of(11, 13, 15);
            }

            List<String> activeQuests = clan.getActiveQuests();
            for (int i = 0; i < questSlots.size(); i++) {
                String questId = i < activeQuests.size() ? activeQuests.get(i) : null;
                Map<String, Object> questData = questId != null ?
                        plugin.getQuestManager().getQuestDisplayData(questId, clan) : new HashMap<>();

                String displayName = questId != null ?
                        (String) questData.getOrDefault("display_name", "Нет квеста") : "Нет квеста";
                String materialName = questId != null ?
                        (String) questData.getOrDefault("material", "PAPER") : "PAPER";
                boolean completed = questId != null && (boolean) questData.getOrDefault("completed", false);

                if (completed) {
                    displayName = "&#FFD600✔ " + displayName;
                }

                List<String> lore = new ArrayList<>();
                if (questId != null) {
                    @SuppressWarnings("unchecked")
                    List<String> questLore = (List<String>) questData.getOrDefault("lore", new ArrayList<>());
                    int amount = (int) questData.getOrDefault("amount", 1);
                    int progress = (int) questData.getOrDefault("progress", 0);
                    int reward = (int) questData.getOrDefault("reward", 0);

                    for (String line : questLore) {
                        line = line.replace("{amount}", String.valueOf(amount))
                                .replace("{progress}", String.valueOf(progress))
                                .replace("{reward}", String.valueOf(reward));
                        lore.add(line);
                    }
                } else {
                    lore.add("&7Нет доступных квестов");
                }

                Material material = Material.getMaterial(materialName.toUpperCase());
                if (material == null) material = Material.PAPER;

                ItemStack questItem = new ItemStack(material);
                ItemMeta meta = questItem.getItemMeta();
                if (meta != null) {
                    meta.displayName(ColorUtils.toComponent(displayName));
                    List<Component> loreComponents = new ArrayList<>();
                    for (String line : lore) {
                        loreComponents.add(ColorUtils.toComponent(line));
                    }
                    meta.lore(loreComponents);
                    questItem.setItemMeta(meta);
                }

                int slot = questSlots.get(i);
                inventory.setItem(slot, questItem);
            }
        }

        if (menuId.equals("player-glow")) {
            List<String> members = clan.getMembers();
            ConfigurationSection membersSection = menuConfig.getConfigurationSection("members");
            if (membersSection != null) {
                int startSlot = membersSection.getInt("start-slot", 0);
                ConfigurationSection memberItemConfig = membersSection.getConfigurationSection("member-glow");
                if (memberItemConfig != null) {
                    for (int i = 0; i < members.size(); i++) {
                        int currentSlot = startSlot + i;
                        if (currentSlot >= inventory.getSize()) break;

                        try {
                            UUID memberUUID = UUID.fromString(members.get(i));
                            String memberName = Bukkit.getOfflinePlayer(memberUUID).getName();
                            if (memberName == null) memberName = "Неизвестный";

                            String memberGlowColor = clan.getPlayerGlowColor(memberUUID);
                            String glowDisplay = memberGlowColor != null ? plugin.getGlowManager().getColorDisplayName(memberGlowColor) : "Нет";

                            String materialName = memberItemConfig.getString("material", "PLAYER_HEAD");
                            ItemStack memberItem;

                            if (materialName.startsWith("basehead-")) {
                                String base64 = materialName.substring("basehead-".length());
                                memberItem = createCustomHead(base64);
                            } else {
                                Material memberMaterial = Material.getMaterial(materialName.toUpperCase());
                                if (memberMaterial == null) memberMaterial = Material.PLAYER_HEAD;
                                memberItem = new ItemStack(memberMaterial);
                            }

                            ItemMeta memberMeta = memberItem.getItemMeta();

                            if (memberMeta != null) {
                                String memberDisplayName = memberItemConfig.getString("display-name", memberItemConfig.getString("display_name", "&#FFD600{member_name}"))
                                        .replace("{member_name}", memberName)
                                        .replace("{member_glow_color}", glowDisplay);
                                memberMeta.displayName(ColorUtils.toComponent(memberDisplayName));

                                List<String> memberLore = memberItemConfig.getStringList("lore");
                                List<Component> loreComponents = new ArrayList<>();
                                for (String line : memberLore) {
                                    line = line.replace("{member_name}", memberName)
                                            .replace("{member_glow_color}", glowDisplay);
                                    loreComponents.add(ColorUtils.toComponent(line));
                                }
                                memberMeta.lore(loreComponents);

                                if (memberMeta instanceof SkullMeta skullMeta) {
                                    Player memberPlayer = Bukkit.getPlayer(memberUUID);
                                    if (memberPlayer != null && memberPlayer.isOnline()) {
                                        skullMeta.setOwningPlayer(memberPlayer);
                                    } else {
                                        skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(memberUUID));
                                    }
                                }

                                memberMeta.getPersistentDataContainer().set(
                                        new NamespacedKey(plugin, "target_uuid"),
                                        PersistentDataType.STRING,
                                        memberUUID.toString()
                                );

                                memberItem.setItemMeta(memberMeta);
                            }

                            inventory.setItem(currentSlot, memberItem);
                        } catch (IllegalArgumentException ignored) {}
                    }
                }
            }
        }

        ConfigurationSection itemsSection = menuConfig.getConfigurationSection("items");
        if (itemsSection != null) {
            for (String itemKey : itemsSection.getKeys(false)) {
                ConfigurationSection itemConfig = itemsSection.getConfigurationSection(itemKey);
                if (itemConfig != null) {
                    if (itemConfig.contains("item")) {
                        createAndPlaceItemOldStructure(itemConfig, inventory, clan);
                    } else {
                        createAndPlaceItemsNewStructure(itemConfig, inventory, clan);
                    }
                }
            }
        }

        if (menuId.equals("member-glow") && targetUUID != null) {
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                ItemStack item = inventory.getItem(slot);
                if (item != null && item.getType() != Material.AIR) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.getPersistentDataContainer().set(
                                new NamespacedKey(plugin, "target_uuid"),
                                PersistentDataType.STRING,
                                targetUUID
                        );
                        item.setItemMeta(meta);
                    }
                }
            }
        }

        return inventory;
    }

    private void createAndPlaceItemOldStructure(ConfigurationSection itemConfig, Inventory inventory, ClanData clan) {
        ConfigurationSection itemSection = itemConfig.getConfigurationSection("item");
        if (itemSection == null) return;

        ConfigurationSection actionSection = itemConfig.getConfigurationSection("action");
        if (actionSection != null && "open_menu".equals(actionSection.getString("type"))
                && "storage".equals(actionSection.getString("value"))) {
            if (!plugin.getConfigManager().isStorageEnabled()) {
                return;
            }
        }

        String materialName = itemSection.getString("material", "STONE");
        ItemStack item;

        if (materialName.startsWith("basehead-")) {
            String base64 = materialName.substring("basehead-".length());
            item = createCustomHead(base64);
        } else {
            Material material = Material.getMaterial(materialName.toUpperCase());
            if (material == null) material = Material.STONE;
            int itemAmount = itemSection.getInt("amount", 1);
            item = new ItemStack(material, itemAmount);
        }

        ItemMeta meta = item.getItemMeta();

        String displayName = itemSection.getString("display-name", materialName);
        if (meta != null) {
            meta.displayName(ColorUtils.toComponent(displayName));

            List<String> lore = itemSection.getStringList("lore");
            List<Component> coloredLore = lore.stream()
                    .map(s -> replacePlaceholders(s, clan))
                    .map(ColorUtils::toComponent)
                    .collect(Collectors.toList());
            meta.lore(coloredLore);
            item.setItemMeta(meta);
        }

        int slot = itemSection.getInt("slot", -1);
        if (slot >= 0 && slot < inventory.getSize()) {
            inventory.setItem(slot, item);
        }
    }

    private void createAndPlaceItemsNewStructure(ConfigurationSection itemConfig, Inventory inventory, ClanData clan) {
        ConfigurationSection actionSection = itemConfig.getConfigurationSection("action");
        if (actionSection != null && "open_menu".equals(actionSection.getString("type"))
                && "storage".equals(actionSection.getString("value"))) {
            if (!plugin.getConfigManager().isStorageEnabled()) {
                return;
            }
        }

        String materialName = itemConfig.getString("material", "STONE");
        ItemStack item;

        if (materialName.startsWith("basehead-")) {
            String base64 = materialName.substring("basehead-".length());
            item = createCustomHead(base64);
        } else {
            Material material = Material.getMaterial(materialName.toUpperCase());
            if (material == null) material = Material.STONE;
            int itemAmount = itemConfig.getInt("amount", 1);
            item = new ItemStack(material, itemAmount);
        }

        ItemMeta meta = item.getItemMeta();

        String displayName = itemConfig.getString("display_name", materialName);
        if (meta != null) {
            meta.displayName(ColorUtils.toComponent(displayName));

            List<String> lore = itemConfig.getStringList("lore");
            List<Component> coloredLore = lore.stream()
                    .map(s -> replacePlaceholders(s, clan))
                    .map(ColorUtils::toComponent)
                    .collect(Collectors.toList());
            meta.lore(coloredLore);
            item.setItemMeta(meta);
        }

        List<Integer> slots = itemConfig.getIntegerList("slots");
        if (!slots.isEmpty()) {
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

    private ItemStack createCustomHead(String base64) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        if (base64 == null || base64.isEmpty()) return head;

        if (head.getItemMeta() instanceof SkullMeta skullMeta) {
            GameProfile gameProfile = new GameProfile(UUID.randomUUID(), "FunnyClans");
            gameProfile.getProperties().put("textures", new Property("textures", base64));

            try {
                Field profileField = skullMeta.getClass().getDeclaredField("profile");
                profileField.setAccessible(true);

                Object currentProfile = profileField.get(skullMeta);

                if (currentProfile instanceof GameProfile) {
                    profileField.set(skullMeta, gameProfile);
                } else {
                    Class<?> resolvableProfileClass = Class.forName(
                            "net.minecraft.world.item.component.ResolvableProfile"
                    );

                    java.lang.reflect.Constructor<?> constructor = resolvableProfileClass.getDeclaredConstructor(
                            GameProfile.class
                    );
                    constructor.setAccessible(true);
                    Object resolvableProfile = constructor.newInstance(gameProfile);

                    profileField.set(skullMeta, resolvableProfile);
                }
            } catch (Exception e) {
                try {
                    java.lang.reflect.Method setProfileMethod = skullMeta.getClass().getDeclaredMethod(
                            "setProfile", GameProfile.class
                    );
                    setProfileMethod.setAccessible(true);
                    setProfileMethod.invoke(skullMeta, gameProfile);
                } catch (Exception ex) {
                    plugin.getLogger().warning("Failed to create custom head: " + ex.getMessage());
                }
            }

            head.setItemMeta(skullMeta);
        }

        return head;
    }

    private String replacePlaceholders(String text, ClanData clan) {
        return PlaceholderUtils.replaceClanPlaceholders(text, clan);
    }

    public void open(Player player) {
        open(player, "menu", null, null);
    }

    public void open(Player player, String menuId) {
        open(player, menuId, null, null);
    }

    public void open(Player player, String menuId, String targetUUID, String targetName) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        Inventory inventory = createInventory(clan, menuId, targetUUID, targetName);
        if (inventory != null) {
            player.openInventory(inventory);
        }
    }
}