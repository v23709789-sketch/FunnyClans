package me.funnyclans;

import me.funnyclans.commands.ClanCommand;
import me.funnyclans.config.ConfigManager;
import me.funnyclans.config.MenuManager;
import me.funnyclans.config.Messages;
import me.funnyclans.data.ClanData;
import me.funnyclans.data.ClanManager;
import me.funnyclans.database.DatabaseManager;
import me.funnyclans.economy.VaultEconomyManager;
import me.funnyclans.glow.GlowManager;
import me.funnyclans.gui.ClanInfoMenu;
import me.funnyclans.listeners.ClanPointsListeners;
import me.funnyclans.listeners.ClanPvpListener;
import me.funnyclans.listeners.InventoryClickListener;
import me.funnyclans.listeners.ItemClickGUI;
import me.funnyclans.listeners.PlayerJoinListener;
import me.funnyclans.listeners.PlayerQuitListener;
import me.funnyclans.placeholders.ClanPlaceholderExpansion;
import me.funnyclans.utils.ColorUtils;
import me.funnyclans.utils.MessageUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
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

    @Override
    public void onEnable() {
        instance = this;
        this.configManager = new ConfigManager(this);
        this.messages = new Messages(this);
        this.databaseManager = new DatabaseManager(this);
        this.databaseManager.setupDatabase();
        this.economyManager = new VaultEconomyManager(this);
        this.menuManager = new MenuManager(this);
        this.clanInfoMenu = new ClanInfoMenu(this);

        configManager.loadConfig();
        configManager.loadClanLevelsConfig();

        this.clanManager = new ClanManager(this);
        clanManager.loadAllClans();

        this.glowManager = new GlowManager(this);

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

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new ClanPlaceholderExpansion(this).register();
            getLogger().info("Registered ClanPlaceholderExpansion");
        } else {
            getLogger().warning("PlaceholderAPI not found, ClanPlaceholderExpansion will not be registered.");
        }
        getServer().getPluginManager().registerEvents(new InventoryClickListener(), this);
        getLogger().info("FunnyClans has been enabled!");
    }

    @Override
    public void onDisable() {
        if (clanManager != null) {
            clanManager.saveAllClans();
        }
        if (glowManager != null) {
            glowManager.disable();
        }
        if (databaseManager != null) {
            databaseManager.closeConnection();
        }
        getLogger().info("FunnyClans has been disabled.");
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

    public void sendClickableMessage(Player player, String message, String command) {
        net.md_5.bungee.api.chat.TextComponent component = new net.md_5.bungee.api.chat.TextComponent(
                net.md_5.bungee.api.chat.TextComponent.fromLegacyText(ColorUtils.colorize(message))
        );
        component.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(
                net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, command
        ));
        component.setHoverEvent(new net.md_5.bungee.api.chat.HoverEvent(
                net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT,
                new net.md_5.bungee.api.chat.ComponentBuilder(ColorUtils.colorize("&7Нажмите чтобы выполнить")).create()
        ));
        player.spigot().sendMessage(component);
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
        String prefix = getPrefix();
        for (String line : messageList) {
            String formattedLine = ColorUtils.colorize(MessageUtils.formatMessage(line, replacements));
            sender.sendMessage(prefix + formattedLine);
        }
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