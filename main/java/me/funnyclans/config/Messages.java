package me.funnyclans.config;

import org.bukkit.configuration.file.YamlConfiguration;
import me.funnyclans.FunnyClans;
import me.funnyclans.utils.ColorUtils;
import java.io.File;
import java.util.List;

public class Messages {

    private final FunnyClans plugin;
    private YamlConfiguration config;
    public File file;
    public String fileName = "messages.yml";

    public Messages(FunnyClans plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), fileName);
        this.config = YamlConfiguration.loadConfiguration(file);
        load();
    }

    public void load() {
        if (!file.exists()) {
            plugin.getLogger().info(fileName + " не найден. Создаю файл из ресурсов плагина.");
            plugin.saveResource(fileName, false);
        }
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public String getMessage(String path) {
        String msg = config.getString(path);
        if (msg == null) {
            plugin.getLogger().warning("Сообщение " + path + " не найдено в " + fileName + "!");
            return "&cMessage not found: " + path;
        }
        return ColorUtils.colorize(msg);
    }

    public List<String> getStringList(String path) {
        List<String> list = config.getStringList(path);
        if (list == null) {
            plugin.getLogger().warning("List " + path + " не найден в " + fileName + "!");
            return null;
        }
        return list;
    }

    public YamlConfiguration getConfig() {
        return config;
    }

    public String getPrefix() {
        return getMessage("prefix");
    }
}