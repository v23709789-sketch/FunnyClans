package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.gui.ClanMenuGUI;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class MenuCommand implements SubCommand {

    private final FunnyClans plugin;

    public MenuCommand(FunnyClans plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.menu")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        ClanMenuGUI mainMenuGUI = new ClanMenuGUI(plugin);
        mainMenuGUI.open(player);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getSubCommandName() {
        return "menu";
    }
}