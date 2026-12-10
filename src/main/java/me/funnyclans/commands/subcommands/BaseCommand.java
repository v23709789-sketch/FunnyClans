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
        if (!player.hasPermission("funnyclans.clan.home")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (!plugin.hasClanPermission(clan, player.getUniqueId().toString(), "home")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length == 0) {
            listHomes(player, clan);
        } else {
            String homeName = args[0];
            teleportToHome(player, clan, homeName);
        }
    }

    private void listHomes(Player player, ClanData clan) {
        if (clan.getBases().isEmpty()) {
            plugin.sendPrefixedErrorMessage(player, "clan-home-not-set");
            return;
        }

        List<String> homeEntries = new ArrayList<>();
        for (Map.Entry<String, Location> entry : clan.getBases().entrySet()) {
            String homeName = entry.getKey();
            String homeEntry = MessageUtils.formatMessage(plugin.getMessageManager().getMessage("clan-home-list-entry"),
                    "{home}", homeName);
            homeEntries.add(homeEntry);
        }

        plugin.sendMultilineMessage(player, plugin.getMessageManager().getStringList("clan-home-list"),
                "{clan}", clan.getClanName(),
                "{home_list}", String.join("\n", homeEntries)
        );
    }

    private void teleportToHome(Player player, ClanData clan, String homeName) {
        Location homeLocation = clan.getBase(homeName);
        if (homeLocation == null) {
            plugin.sendPrefixedErrorMessage(player, "clan-home-not-found");
            return;
        }

        player.teleport(homeLocation);
        plugin.sendPrefixedMessage(player, "teleported-to-home",
                "{home}", homeName);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        List<String> completions = new ArrayList<>();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

        if (clan != null) {
            if (args.length == 1) {
                String currentArg = args[0].toLowerCase();
                for (String homeName : clan.getBases().keySet()) {
                    if (homeName.toLowerCase().startsWith(currentArg)) {
                        completions.add(homeName);
                    }
                }
            }
        }
        return completions;
    }

    @Override
    public String getSubCommandName() {
        return "home";
    }
}