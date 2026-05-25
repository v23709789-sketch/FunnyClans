package me.funnyclans.config;

import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.ClanInfoMenu;
import me.funnyclans.gui.ClanMenuGUI;
import me.funnyclans.gui.ClanStorageGUI;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public class MenuManager {
    private final FunnyClans plugin;
    private final Map<String, YamlConfiguration> menuConfigs = new HashMap();
    private final File menusFolder;

    public MenuManager(FunnyClans plugin) {
        this.plugin = plugin;
        this.menusFolder = new File(plugin.getDataFolder(), "menus");
        this.loadMenus();
    }

    public void loadMenus() {
        this.plugin.getLogger().info("Loading menus from menus folder...");

        if (!menusFolder.exists()) {
            if (menusFolder.mkdirs()) {
                plugin.getLogger().info("Created menus folder.");
                copyDefaultMenus();
            } else {
                plugin.getLogger().severe("Failed to create menus folder!");
                return;
            }
        }

        this.loadMenuConfig("menu", "menu.yml");
        this.loadMenuConfig("storage", "storage.yml");
        this.loadMenuConfig("player-manage", "player-manage.yml");
        this.loadMenuConfig("clan-info", "clan-info.yml");
        this.loadMenuConfig("glow", "glow.yml");
        this.plugin.getLogger().info("Loaded " + this.menuConfigs.size() + " menu configurations.");
    }

    private void copyDefaultMenus() {
        String[] menuFiles = {"menu.yml", "player-manage.yml", "storage.yml", "clan-info.yml", "glow.yml"};

        for (String fileName : menuFiles) {
            File menuFile = new File(menusFolder, fileName);

            if (!menuFile.exists()) {
                InputStream resource = this.plugin.getResource("menus/" + fileName);
                if (resource != null) {
                    this.plugin.saveResource("menus/" + fileName, false);
                    this.plugin.getLogger().info("Created " + fileName + " from JAR resources.");
                }
            }
        }
    }

    private void loadMenuConfig(String menuId, String fileName) {
        File menuFile = new File(this.menusFolder, fileName);

        if (!menuFile.exists()) {
            this.plugin.getLogger().warning(fileName + " does not exist in menus folder!");
            return;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(menuFile);
        this.menuConfigs.put(menuId, config);
        this.plugin.getLogger().info("Loaded menu config: " + menuId + " from " + fileName);
    }

    public YamlConfiguration getMenuConfig(String menuId) {
        return this.menuConfigs.get(menuId);
    }

    public Map<String, YamlConfiguration> getMenuConfigs() {
        return this.menuConfigs;
    }

    public String getMenuTitle(String menuId) {
        YamlConfiguration config = getMenuConfig(menuId);
        if (config != null && config.getString("menu-title") != null) {
            return ColorUtils.colorize(config.getString("menu-title"));
        }
        return ColorUtils.colorize("&8Меню Клана");
    }

    public void openMenu(Player player, String menuId) {
        YamlConfiguration menuConfig = this.getMenuConfig(menuId);
        if (menuConfig == null) {
            player.sendMessage(plugin.getPrefix() + ColorUtils.colorize("&cМеню '" + menuId + "' не найдено!"));
        } else {
            switch (menuId.toLowerCase()) {
                case "menu":
                    ClanMenuGUI mainMenuGUI = new ClanMenuGUI(this.plugin);
                    mainMenuGUI.open(player);
                    break;
                case "storage":
                    if (!this.plugin.getConfigManager().isStorageEnabled()) {
                        this.plugin.sendPrefixedErrorMessage(player, "storage-disabled");
                        return;
                    }
                    ClanData clanForStorage = this.plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                    if (clanForStorage == null) {
                        this.plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                        return;
                    }

                    ClanStorageGUI storageGUI = new ClanStorageGUI(this.plugin, clanForStorage);
                    storageGUI.open(player);
                    break;
                case "clan-info":
                    ClanInfoMenu clanInfoMenu = this.plugin.getClanInfoMenu();
                    clanInfoMenu.open(player);
                    break;
                case "glow":
                    ClanData clanForGlow = this.plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                    if (clanForGlow == null) {
                        this.plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                        return;
                    }

                    me.funnyclans.gui.GlowGUI glowGUI = new me.funnyclans.gui.GlowGUI(this.plugin);
                    glowGUI.open(player);
                    break;
            }

        }
    }

    public File getMenusFolder() {
        return menusFolder;
    }

    public void reloadMenus() {
        menuConfigs.clear();
        loadMenus();
    }
}