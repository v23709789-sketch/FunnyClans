package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.GlowGUI;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class GlowCommand implements SubCommand {

    private final FunnyClans plugin;

    public GlowCommand(FunnyClans plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getSubCommandName() {
        return "glow";
    }

    @Override
    public void execute(Player player, String[] args) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "glow")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        GlowGUI glowGUI = new GlowGUI(plugin);
        glowGUI.open(player);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return Collections.emptyList();
    }
}