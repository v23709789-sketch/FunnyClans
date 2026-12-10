package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class ReloadCommand implements SubCommand {

    private final FunnyClans plugin;

    public ReloadCommand(FunnyClans plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getSubCommandName() {
        return "reload";
    }

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.admin.reload")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        plugin.getLogger().info("Reloading FunnyClans...");
        plugin.getClanManager().saveAllClans();
        plugin.getConfigManager().loadConfig();
        plugin.getConfigManager().loadClanLevelsConfig();
        plugin.getConfigManager().loadMobPointsConfig();
        plugin.getConfigManager().loadClanRankConfigs();
        plugin.getMessages().load();
        plugin.getMenuManager().reloadMenus();
        plugin.getClanManager().loadMobPoints();
        plugin.reloadClanInfoMenu();

        plugin.getLogger().info("FunnyClans reloaded.");
        plugin.sendPrefixedMessage(player, "reload-success");
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return Collections.emptyList();
    }
}