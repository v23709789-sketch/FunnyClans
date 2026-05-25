package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.MessageUtils;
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

        String type = "балансу";
        List<Map.Entry<String, ClanData>> sortedClans = new ArrayList<>(plugin.getClanManager().getClans().entrySet());
        sortedClans.sort(Comparator.comparingDouble(entry -> entry.getValue().getBalance()));
        Collections.reverse(sortedClans);

        List<String> messageLines = plugin.getMessages().getStringList("clan-top");
        if (messageLines == null || messageLines.isEmpty()) {
            plugin.getLogger().warning("clan-top message is not configured in messages.yml!");
            plugin.sendPrefixedErrorMessage(player, "clan-top-no-clans-found");
            return;
        }

        List<String> formattedMessageLines = new ArrayList<>();
        for (String line : messageLines) {
            String formattedLine = line.replace("{type}", type);
            for (int i = 1; i <= 10; i++) {
                String clanNamePlaceholder = "{clan_" + i + "}";
                String valuePlaceholder = "{value_" + i + "}";
                String clanName = "Нет клана";
                String value = "0.00";

                if (i <= sortedClans.size()) {
                    Map.Entry<String, ClanData> entry = sortedClans.get(i - 1);
                    if (entry != null && entry.getKey() != null) {
                        clanName = entry.getKey();
                        value = String.format("%.2f", entry.getValue().getBalance());
                    }
                }

                formattedLine = formattedLine.replace(clanNamePlaceholder, clanName);
                formattedLine = formattedLine.replace(valuePlaceholder, value);
            }
            formattedMessageLines.add(formattedLine);
        }
        plugin.sendMultilineMessage(player, formattedMessageLines);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return new ArrayList<>();
    }

    @Override
    public String getSubCommandName() {
        return "top";
    }
}