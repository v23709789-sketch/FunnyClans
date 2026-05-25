package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class ChatCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "not-in-a-clan");
            return;
        }

        if (args.length == 0) {
            plugin.sendPrefixedErrorMessage(player, "clan-chat-no-message");
            return;
        }

        StringBuilder messageBuilder = new StringBuilder();
        for (String arg : args) {
            messageBuilder.append(arg).append(" ");
        }
        String message = messageBuilder.toString().trim();

        String chatFormat = plugin.getConfigManager().getClanChatMessageFormat();

        chatFormat = chatFormat.replace("{player}", player.getName());
        chatFormat = chatFormat.replace("{message}", message);
        String finalMessage = ColorUtils.colorize(chatFormat);

        clan.sendMessage(finalMessage);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getSubCommandName() {
        return "chat";
    }
}