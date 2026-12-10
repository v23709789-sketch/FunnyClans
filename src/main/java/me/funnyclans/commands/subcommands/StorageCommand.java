package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.gui.ClanStorageGUI;
import org.bukkit.entity.Player;
import java.util.Collections;
import java.util.List;

public class StorageCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public String getSubCommandName() {
        return "storage";
    }

    @Override
    public void execute(final Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.storage")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (!plugin.getConfigManager().isStorageEnabled()) {
            plugin.sendPrefixedErrorMessage(player, "storage-disabled");
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        ClanStorageGUI storageGUI = new ClanStorageGUI(plugin, clan);
        storageGUI.open(player);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return Collections.emptyList();
    }
}