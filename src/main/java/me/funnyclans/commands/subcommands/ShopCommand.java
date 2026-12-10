package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.ClanMenuGUI;
import org.bukkit.entity.Player;

import java.util.List;

public class ShopCommand implements SubCommand {

    private final FunnyClans plugin;

    public ShopCommand(FunnyClans plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.shop")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (plugin.getMenuManager().getMenuConfig("shop") == null) {
            plugin.sendPrefixedErrorMessage(player, "menu-not-found", "{menu}", "shop");
            return;
        }

        ClanMenuGUI shopGUI = new ClanMenuGUI(plugin);
        shopGUI.open(player, "shop");
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return List.of();
    }

    @Override
    public String getSubCommandName() {
        return "shop";
    }
}