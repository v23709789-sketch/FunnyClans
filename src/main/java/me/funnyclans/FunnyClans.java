package me.funnyclans;

import me.funnyclans.commands.ClanCommand;
import me.funnyclans.config.ConfigManager;
import me.funnyclans.config.MenuManager;
import me.funnyclans.config.Messages;
import me.funnyclans.data.ClanData;
import me.funnyclans.data.ClanManager;
import me.funnyclans.data.QuestManager;
import me.funnyclans.database.DatabaseManager;
import me.funnyclans.economy.VaultEconomyManager;
import me.funnyclans.glow.GlowManager;
import me.funnyclans.gui.ClanInfoMenu;
import me.funnyclans.listeners.*;
import me.funnyclans.placeholders.ClanPlaceholderExpansion;
import me.funnyclans.utils.ColorUtils;
import me.funnyclans.utils.MessageUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Objects;

public final class FunnyClans extends JavaPlugin {

    private static FunnyClans instance;
    private ClanManager clanManager;
    private DatabaseManager databaseManager;
    private VaultEconomyManager economyManager;
    private ConfigManager configManager;
    private Messages messages;
    private MenuManager menuManager;
    private ClanInfoMenu clanInfoMenu;
    private GlowManager glowManager;
    private ClanPlaceholderExpansion placeholderExpansion;
    private QuestManager questManager;

    @Override
    public void onEnable() {
        instance = this;
        this.configManager = new ConfigManager(this);
        this.messages = new Messages(this);
        this.databaseManager = new DatabaseManager(this);
        this.databaseManager.setupDatabase();
        this.economyManager = new VaultEconomyManager();
        this.menuManager = new MenuManager(this);
        this.clanInfoMenu = new ClanInfoMenu(this);

        configManager.loadConfig();
        configManager.loadClanLevelsConfig();

        this.clanManager = new ClanManager(this);
        clanManager.loadAllClans();

        this.glowManager = new GlowManager(this);
        this.questManager = new QuestManager(this);

        ClanCommand clanCommand = new ClanCommand(this);
        Objects.requireNonNull(getCommand("clan")).setExecutor(clanCommand);
        Objects.requireNonNull(getCommand("clan")).setTabCompleter(clanCommand);
        getServer().getPluginManager().registerEvents(new ClanPointsListeners(this), this);
        getServer().getPluginManager().registerEvents(new InventoryClickListener(), this);
        getServer().getPluginManager().registerEvents(new ItemClickGUI(this), this);
        PlayerJoinListener playerJoinListener = new PlayerJoinListener(this);
        getServer().getPluginManager().registerEvents(playerJoinListener, this);
        getServer().getPluginManager().registerEvents(new ClanPvpListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new QuestListener(this), this);

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            placeholderExpansion = new ClanPlaceholderExpansion(this);
            placeholderExpansion.register();
            getLogger().info("Registered ClanPlaceholderExpansion");
        } else {
            getLogger().warning("PlaceholderAPI not found, ClanPlaceholderExpansion will not be registered.");
        }
        getLogger().info("FunnyClans has been enabled!");
    }

    @Override
    public void onDisable() {
        if (clanManager != null) {
            clanManager.saveAllClans();
            clanManager.getClans().clear();
        }
        if (glowManager != null) {
            glowManager.disable();
        }
        if (databaseManager != null) {
            databaseManager.closeConnection();
        }
        getLogger().info("FunnyClans has been disabled.");
    }

    public QuestManager getQuestManager() {
        return questManager;
    }


    public static FunnyClans getInstance() {
        return instance;
    }

    public GlowManager getGlowManager() {
        return glowManager;
    }

    public ClanManager getClanManager() {
        return clanManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public VaultEconomyManager getEconomyManager() {
        return economyManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public Messages getMessages() {
        return messages;
    }

    public MenuManager getMenuManager() {
        return menuManager;
    }

    public ClanInfoMenu getClanInfoMenu() {
        return clanInfoMenu;
    }

    public ClanPlaceholderExpansion getPlaceholderExpansion() {
        return placeholderExpansion;
    }

    public String getPrefix() {
        String prefix = messages.getMessage("prefix");
        return ColorUtils.colorize(MessageUtils.formatMessage(prefix));
    }

    public void sendMessage(CommandSender sender, String messageKey, String... replacements) {
        String message = messages.getMessage(messageKey);
        if (message == null) {
            sender.sendMessage(ColorUtils.colorize("&cMessage key not found: " + messageKey));
            return;
        }
        String formattedMessage = ColorUtils.colorize(MessageUtils.formatMessage(message, replacements));
        sender.sendMessage(formattedMessage);
    }

    public void sendPrefixedMessage(CommandSender sender, String messageKey, String... replacements) {
        String prefix = getPrefix();
        String message = messages.getMessage(messageKey);
        if (message == null) {
            sender.sendMessage(ColorUtils.colorize("&cMessage key not found: " + messageKey));
            return;
        }
        String formattedMessage = ColorUtils.colorize(MessageUtils.formatMessage(message, replacements));
        sender.sendMessage(prefix + formattedMessage);
    }

    public void sendPrefixedErrorMessage(CommandSender sender, String messageKey, String... replacements) {
        String prefix = getPrefix();
        String message = messages.getMessage(messageKey);
        if (message == null) {
            sender.sendMessage(ColorUtils.colorize("&cMessage key not found: " + messageKey));
            return;
        }
        String formattedMessage = ColorUtils.colorize(MessageUtils.formatMessage(message, replacements));
        sender.sendMessage(prefix + formattedMessage);
    }

    public void sendMultilineMessage(CommandSender sender, String messageKey, String... replacements) {
        List<String> messageList = messages.getStringList(messageKey);
        if (messageList == null || messageList.isEmpty()) {
            sender.sendMessage(ColorUtils.colorize("&cMessage key not found or is not a list: " + messageKey));
            return;
        }
        for (String line : messageList) {
            String formattedLine = ColorUtils.colorize(MessageUtils.formatMessage(line, replacements));
            sender.sendMessage(formattedLine);
        }
    }

    public void reloadClanInfoMenu() {
        this.clanInfoMenu = new ClanInfoMenu(this);
    }

    public boolean hasClanPermission(ClanData clan, String playerId, String permission) {
        return clan.hasPlayerPermission(playerId, permission);
    }

    public void sendMultilineMessage(CommandSender sender, List<String> messageLines, String... replacements) {
        for (String line : messageLines) {
            String formattedLine = ColorUtils.colorize(MessageUtils.formatMessage(line, replacements));
            sender.sendMessage(formattedLine);
        }
    }

    public Messages getMessageManager() {
        return messages;
    }
}