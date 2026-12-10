package me.funnyclans.config;

import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import me.funnyclans.FunnyClans;
import org.bukkit.configuration.file.YamlConfiguration;

public class MenuManager {
    private final FunnyClans plugin;
    private final Map<String, YamlConfiguration> menuConfigs = new HashMap<>();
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
            } else {
                plugin.getLogger().severe("Failed to create menus folder!");
                return;
            }
        }

        copyDefaultMenus();

        File[] menuFiles = menusFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (menuFiles != null) {
            for (File menuFile : menuFiles) {
                String fileName = menuFile.getName();
                String menuId = fileName.replace(".yml", "");
                loadMenuConfig(menuId, fileName);
            }
        }

        this.plugin.getLogger().info("Loaded " + this.menuConfigs.size() + " menu configurations.");
    }

    private void copyDefaultMenus() {
        String[] menuFiles = {"menu.yml", "player-manage.yml", "storage.yml", "clan-info.yml", "glow.yml", "shop.yml", "quest.yml", "player-glow.yml", "member-glow.yml"};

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
        YamlConfiguration config = YamlConfiguration.loadConfiguration(menuFile);
        this.menuConfigs.put(menuId, config);
        this.plugin.getLogger().info("Loaded menu config: " + menuId);
    }

    public YamlConfiguration getMenuConfig(String menuId) {
        return this.menuConfigs.get(menuId);
    }

    public Map<String, YamlConfiguration> getMenuConfigs() {
        return this.menuConfigs;
    }


    public void reloadMenus() {
        menuConfigs.clear();
        loadMenus();
    }
}