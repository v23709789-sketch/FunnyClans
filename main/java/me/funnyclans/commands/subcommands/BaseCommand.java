package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.MessageUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BaseCommand implements SubCommand {

    public FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.base")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "sethome")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length == 0) {
            listBases(player, clan);
        } else {
            String baseName = args[0];
            teleportToBase(player, clan, baseName);
        }
    }

    private void listBases(Player player, ClanData clan) {
        if (clan.getBases().isEmpty()) {
            plugin.sendPrefixedErrorMessage(player, "clan-base-not-set");
            return;
        }

        List<String> baseEntries = new ArrayList<>();
        for (Map.Entry<String, Location> entry : clan.getBases().entrySet()) {
            String baseName = entry.getKey();
            String baseEntry = MessageUtils.formatMessage(plugin.getMessageManager().getMessage("clan-base-list-entry"),
                    "{base}", baseName);
            baseEntries.add(baseEntry);
        }

        plugin.sendMultilineMessage(player, plugin.getMessageManager().getStringList("clan-base-list"),
                "{clan}", clan.getClanName(),
                "{base_list}", String.join("\n", baseEntries)
        );
    }

    private void teleportToBase(Player player, ClanData clan, String baseName) {
        Location baseLocation = clan.getBase(baseName);
        if (baseLocation == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-base-not-found");
            return;
        }

        player.teleport(baseLocation);
        plugin.sendPrefixedMessage(player, "teleported-to-base",
                "{base}", baseName);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        List<String> completions = new ArrayList<>();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

        if (clan != null) {
            if (args.length == 1) {
                String currentArg = args[0].toLowerCase();
                for (String baseName : clan.getBases().keySet()) {
                    if (baseName.toLowerCase().startsWith(currentArg)) {
                        completions.add(baseName);
                    }
                }
            }
        }
        return completions;
    }

    @Override
    public String getSubCommandName() {
        return "base";
    }
}