package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

public class PointsTakeCommand implements SubCommand {

    private final FunnyClans plugin;

    public PointsTakeCommand(FunnyClans plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(Player player, String[] args) {
        if (player != null && !player.hasPermission("funnyclans.admin.points")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length < 3) {
            if (player != null) {
                plugin.sendPrefixedErrorMessage(player, "invalid-argument");
            }
            return;
        }

        String type = args[0].toLowerCase();
        String clanName = args[1];
        int amount;

        try {
            amount = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            if (player != null) {
                plugin.sendPrefixedErrorMessage(player, "invalid-number", "{number}", args[2]);
            }
            return;
        }

        ClanData clan = plugin.getClanManager().getClan(clanName);
        if (clan == null) {
            if (player != null) {
                plugin.sendPrefixedErrorMessage(player, "clan-not-found", "{clan}", clanName);
            }
            return;
        }

        String pointsName;
        if (type.equals("gpoints")) {
            int current = clan.getGPoints();
            if (current < amount) amount = current;
            clan.addGPoints(-amount);
            pointsName = plugin.getConfigManager().getConfig().getString("gpoints-name", "поинтов");
        } else {
            int current = clan.getPoints();
            if (current < amount) amount = current;
            clan.addPoints(-amount);
            pointsName = plugin.getConfigManager().getConfig().getString("points-name", "очков");
        }

        plugin.getDatabaseManager().saveClan(clan);

        String msg = plugin.getMessages().getMessage("clan-points-take-success");
        msg = msg.replace("{clan}", clan.getClanName())
                .replace("{points}", String.valueOf(amount))
                .replace("{points_name}", pointsName);
        msg = me.funnyclans.utils.ColorUtils.colorize(msg);

        Objects.requireNonNullElseGet(player, Bukkit::getConsoleSender).sendMessage(msg);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length == 1) {
            return List.of("points", "gpoints");
        }
        if (args.length == 2) {
            return plugin.getClanManager().getClans().values().stream()
                    .map(clan -> ColorUtils.stripColor(clan.getClanName()))
                    .toList();
        }
        return List.of();
    }

    @Override
    public String getSubCommandName() {
        return "take";
    }
}