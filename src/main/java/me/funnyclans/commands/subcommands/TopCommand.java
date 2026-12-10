package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.entity.Player;

import java.util.*;

public class TopCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.top")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (plugin.getClanManager().getClans().isEmpty()) {
            plugin.sendPrefixedErrorMessage(player, "clan-top-no-clans-found");
            return;
        }

        String sortType = "level";
        String typeName = "уровню";

        if (args.length >= 2) {
            typeName = switch (args[1].toLowerCase()) {
                case "balance", "bal", "money" -> {
                    sortType = "balance";
                    yield "балансу";
                }
                case "points", "point" -> {
                    sortType = "points";
                    yield "очкам";
                }
                case "members", "member" -> {
                    sortType = "members";
                    yield "участникам";
                }
                default -> {
                    sortType = "level";
                    yield "уровню";
                }
            };
        }

        List<ClanData> clanList = new ArrayList<>(plugin.getClanManager().getClans().values());

        switch (sortType) {
            case "balance":
                clanList.sort((c1, c2) -> Double.compare(c2.getBalance(), c1.getBalance()));
                break;
            case "points":
                clanList.sort((c1, c2) -> Integer.compare(c2.getPoints(), c1.getPoints()));
                break;
            case "members":
                clanList.sort((c1, c2) -> Integer.compare(c2.getMemberIds().size(), c1.getMemberIds().size()));
                break;
            case "level":
            default:
                clanList.sort((c1, c2) -> {
                    int levelCompare = Integer.compare(c2.getLevel(), c1.getLevel());
                    if (levelCompare == 0) {
                        return Integer.compare(c2.getPoints(), c1.getPoints());
                    }
                    return levelCompare;
                });
                break;
        }

        List<String> messageLines = plugin.getMessages().getStringList("clan-top");
        if (messageLines == null || messageLines.isEmpty()) {
            plugin.getLogger().warning("clan-top message is not configured in messages.yml!");
            plugin.sendPrefixedErrorMessage(player, "clan-top-no-clans-found");
            return;
        }

        List<String> formattedMessageLines = new ArrayList<>();
        for (String line : messageLines) {
            String formattedLine = line.replace("{type}", typeName);
            for (int i = 1; i <= 10; i++) {
                String clanNamePlaceholder = "{clan_" + i + "}";
                String valuePlaceholder = "{value_" + i + "}";
                String clanName = "Нет клана";
                String value = "0";

                if (i <= clanList.size()) {
                    ClanData clan = clanList.get(i - 1);
                    if (clan != null) {
                        clanName = clan.getClanName();

                        value = switch (sortType) {
                            case "balance" -> String.format("%.2f", clan.getBalance());
                            case "points" -> String.valueOf(clan.getPoints());
                            case "members" -> String.valueOf(clan.getMemberIds().size());
                            default -> String.valueOf(clan.getLevel());
                        };
                    }
                }

                formattedLine = formattedLine.replace(clanNamePlaceholder, clanName);
                formattedLine = formattedLine.replace(valuePlaceholder, value);
            }
            formattedMessageLines.add(ColorUtils.colorize(formattedLine));
        }
        plugin.sendMultilineMessage(player, formattedMessageLines);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length == 2) {
            return Arrays.asList("level", "balance", "points", "members");
        }
        return new ArrayList<>();
    }

    @Override
    public String getSubCommandName() {
        return "top";
    }
}