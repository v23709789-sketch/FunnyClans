package me.funnyclans.commands;

import me.funnyclans.FunnyClans;
import me.funnyclans.commands.subcommands.*;
import me.funnyclans.config.ClanRankConfig;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ClanCommand implements CommandExecutor, TabExecutor {

    private final FunnyClans plugin;
    private final Map<String, SubCommand> subCommands;

    public ClanCommand(FunnyClans plugin) {
        this.plugin = plugin;
        this.subCommands = new HashMap<>();
        registerSubCommands();
    }

    private void registerSubCommands() {
        subCommands.put("create", new CreateCommand());
        subCommands.put("invite", new InviteCommand());
        subCommands.put("accept", new AcceptCommand());
        subCommands.put("info", new InfoCommand());
        subCommands.put("delete", new DeleteCommand());
        subCommands.put("pvp", new PvpCommand());
        subCommands.put("sethome", new SetBaseCommand());
        subCommands.put("home", new BaseCommand());
        subCommands.put("delhome", new DelBaseCommand());
        subCommands.put("invest", new InvestCommand());
        subCommands.put("withdraw", new WithdrawCommand());
        subCommands.put("balance", new BalanceCommand());
        subCommands.put("top", new TopCommand());
        subCommands.put("leave", new LeaveCommand());
        subCommands.put("kick", new KickCommand());
        subCommands.put("list", new ListCommand());
        subCommands.put("storage", new StorageCommand());
        subCommands.put("chat", new ChatCommand());
        subCommands.put("menu", new MenuCommand(plugin));
        subCommands.put("reload", new ReloadCommand(plugin));
        subCommands.put("glow", new GlowCommand(plugin));
        subCommands.put("rename", new RenameCommand());
        subCommands.put("shop", new ShopCommand(plugin));
        subCommands.put("quest", new QuestCommand(plugin));
        subCommands.put("points", new PointsCommand(plugin));
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            if (args.length >= 2 && args[0].equalsIgnoreCase("points")) {
                SubCommand subCommand = subCommands.get("points");
                if (subCommand != null) {
                    String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
                    subCommand.execute(null, subArgs);
                }
                return true;
            }
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args.length == 0) {
            sendHelpMessage(player);
            return true;
        }

        String subCommandName = args[0].toLowerCase();

        if (!plugin.getConfigManager().isCommandEnabled(subCommandName)) {
            plugin.sendPrefixedErrorMessage(player, "invalid-argument");
            return true;
        }

        SubCommand subCommand = subCommands.get(subCommandName);

        if (subCommand == null) {
            plugin.sendPrefixedErrorMessage(player, "invalid-argument");
            sendHelpMessage(player);
            return true;
        }

        String[] subArgs = Arrays.copyOfRange(args, 1, args.length);

        if (subCommandName.equals("reload") && !player.hasPermission("funnyclans.admin.reload")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return true;
        }

        if (subCommandName.equals("points") && !player.hasPermission("funnyclans.admin.points")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return true;
        }

        switch (subCommandName) {
            case "menu", "glow" -> {
                ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                if (clan == null) {
                    plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                    return true;
                }
                subCommand.execute(player, subArgs);
                return true;
            }
            case "storage" -> {
                if (!plugin.getConfigManager().isStorageEnabled()) {
                    plugin.sendPrefixedErrorMessage(player, "storage-disabled");
                    return true;
                }
                ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                if (clan == null) {
                    plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
                    return true;
                }
                subCommand.execute(player, subArgs);
                return true;
            }
        }

        subCommand.execute(player, subArgs);
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String alias, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            return Collections.emptyList();
        }

        ClanData playerClan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        List<String> availableCommands = new ArrayList<>(subCommands.keySet());

        if (args.length == 1) {

            availableCommands.removeIf(command -> !plugin.getConfigManager().isCommandEnabled(command));

            if (!player.hasPermission("funnyclans.admin.reload")) {
                availableCommands.remove("reload");
            }

            if (!player.hasPermission("funnyclans.admin.points")) {
                availableCommands.remove("points");
            }

            if (!plugin.getConfigManager().isStorageEnabled()) {
                availableCommands.remove("storage");
            }

            if (playerClan == null) {
                availableCommands.removeIf(command ->
                        !command.equals("create") &&
                                !command.equals("top") &&
                                !command.equals("accept") &&
                                !command.equals("list")
                );
                availableCommands.remove("menu");
                availableCommands.remove("glow");

            } else {
                availableCommands.remove("create");
            }

            String currentArg = args[0].toLowerCase();
            return availableCommands.stream()
                    .filter(s -> s.toLowerCase().startsWith(currentArg))
                    .collect(Collectors.toList());

        } else {
            String subCommandName = args[0].toLowerCase();

            if (!plugin.getConfigManager().isCommandEnabled(subCommandName)) {
                return Collections.emptyList();
            }

            SubCommand subCommand = subCommands.get(subCommandName);
            if (subCommand != null) {
                String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
                List<String> subCommandCompletions = subCommand.tabComplete(player, subArgs);
                if (subCommandCompletions != null && !subCommandCompletions.isEmpty()) {
                    return subCommandCompletions;
                }

                switch (subCommandName) {
                    case "invite" -> {
                        if (args.length == 2) {
                            return Bukkit.getOnlinePlayers().stream()
                                    .filter(p -> !isVanished(p))
                                    .map(Player::getName)
                                    .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                                    .collect(Collectors.toList());
                        }
                    }
                    case "accept" -> {
                        if (args.length == 2) {
                            String invitedClanName = plugin.getClanManager().getPlayerInvitations().get(player.getUniqueId());
                            if (invitedClanName != null) {
                                return List.of(invitedClanName);
                            }
                        } else if (args.length == 3 && args[1].equalsIgnoreCase("отклонить")) {
                            return List.of();
                        }
                    }
                    case "sethome" -> {
                        if (args.length == 2) {
                            return List.of("<название>");
                        }
                    }
                    case "delhome", "home" -> {
                        if (args.length == 2) {
                            ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                            if (clan != null) {
                                return clan.getBases().keySet().stream()
                                        .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                                        .collect(Collectors.toList());
                            }
                        }
                    }
                    case "rank" -> {
                        if (args.length == 2) {
                            ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                            if (clan != null) {
                                return clan.getMemberIds().stream()
                                        .filter(id -> !id.equals(clan.getOwnerId()))
                                        .map(id -> Bukkit.getOfflinePlayer(UUID.fromString(id)).getName())
                                        .filter(name -> name != null && name.toLowerCase().startsWith(args[1].toLowerCase()))
                                        .collect(Collectors.toList());
                            }
                        } else if (args.length == 3) {
                            ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
                            if (clan != null) {
                                String executorRankName = clan.getPlayerRank(player.getUniqueId().toString());
                                ClanRankConfig executorRank = plugin.getConfigManager().getClanRankConfigs().get(executorRankName);

                                if (executorRank == null) {
                                    return Collections.emptyList();
                                }

                                String currentRankArg = args[2].toLowerCase();
                                return plugin.getConfigManager().getClanRankConfigs().values().stream()
                                        .map(ClanRankConfig::getName)
                                        .filter(name -> !name.equals("OWNER"))
                                        .filter(rankName -> rankName.toLowerCase().startsWith(currentRankArg))
                                        .collect(Collectors.toList());
                            }
                        }
                    }
                    case "withdraw" -> {
                        if (args.length == 2) {
                            return List.of("100", "500", "1000");
                        }
                    }
                }
            }
        }

        return Collections.emptyList();
    }

    private boolean isVanished(Player player) {
        try {
            if (player.hasMetadata("vanished")) {
                return player.getMetadata("vanished").get(0).asBoolean();
            }
        } catch (Exception ignored) {}
        return false;
    }

    private void sendHelpMessage(Player player) {
        List<String> helpMessages;
        if (plugin.getClanManager().isPlayerInClan(player.getUniqueId().toString())) {
            plugin.sendMessage(player, "clan-help-header");
            helpMessages = plugin.getMessages().getStringList("in-clan");

        } else {
            plugin.sendMessage(player, "clan-help-header");
            helpMessages = plugin.getMessages().getStringList("not-in-clan");
        }

        if (helpMessages != null) {
            for (String message : helpMessages) {
                player.sendMessage(ColorUtils.colorize(message));
            }
        }
    }
}