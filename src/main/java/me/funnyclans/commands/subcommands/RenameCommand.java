package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class RenameCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public String getSubCommandName() {
        return "rename";
    }

    @Override
    public void execute(Player player, String[] args) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "rename")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length == 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-rename-usage");
            return;
        }

        String rawName = String.join(" ", args);
        String newName = ColorUtils.colorize(rawName);

        String strippedName = ColorUtils.stripColor(newName);
        if (strippedName == null || strippedName.isEmpty()) {
            plugin.sendPrefixedErrorMessage(player, "clan-create-invalid-name-symbols",
                    "{clan}", rawName);
            return;
        }

        if (strippedName.length() > plugin.getConfigManager().getMaxClanNameLength()) {
            plugin.sendPrefixedErrorMessage(player, "clan-create-invalid-name-length",
                    "{clan}", rawName,
                    "{max_length}", String.valueOf(plugin.getConfigManager().getMaxClanNameLength()));
            return;
        }

        if (!strippedName.matches("[a-zA-Zа-яА-ЯёЁ0-9_]+")) {
            plugin.sendPrefixedErrorMessage(player, "clan-create-invalid-name-symbols",
                    "{clan}", rawName);
            return;
        }

        if (plugin.getClanManager().getClan(newName) != null) {
            plugin.sendPrefixedErrorMessage(player, "clan-create-already-exists",
                    "{clan}", rawName);
            return;
        }

        String oldName = clan.getClanName();
        plugin.getClanManager().renameClan(clan, newName);

        if (plugin.getPlaceholderExpansion() != null) {
            plugin.getPlaceholderExpansion().invalidateCache();
        }

        plugin.sendPrefixedMessage(player, "clan-rename-success",
                "{old_name}", oldName,
                "{new_name}", newName);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return Collections.emptyList();
    }
}