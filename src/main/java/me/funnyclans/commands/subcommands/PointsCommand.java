package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PointsCommand implements SubCommand {

    private final FunnyClans plugin;
    private final Map<String, SubCommand> pointsSubCommands = new HashMap<>();

    public PointsCommand(FunnyClans plugin) {
        this.plugin = plugin;
        pointsSubCommands.put("give", new PointsGiveCommand(plugin));
        pointsSubCommands.put("take", new PointsTakeCommand(plugin));
    }

    @Override
    public void execute(Player player, String[] args) {
        if (args.length == 0) {
            if (player != null) {
                plugin.sendPrefixedErrorMessage(player, "invalid-argument");
            }
            return;
        }

        String subName = args[0].toLowerCase();
        SubCommand subCommand = pointsSubCommands.get(subName);

        if (subCommand == null) {
            if (player != null) {
                plugin.sendPrefixedErrorMessage(player, "invalid-argument");
            }
            return;
        }

        String[] subArgs = java.util.Arrays.copyOfRange(args, 1, args.length);
        subCommand.execute(player, subArgs);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length == 1) {
            return List.of("give", "take");
        }
        if (args.length >= 2) {
            SubCommand sub = pointsSubCommands.get(args[0].toLowerCase());
            if (sub != null) {
                String[] subArgs = java.util.Arrays.copyOfRange(args, 1, args.length);
                List<String> completions = sub.tabComplete(player, subArgs);
                if (completions != null) return completions;
            }
        }
        return List.of();
    }

    @Override
    public String getSubCommandName() {
        return "points";
    }
}