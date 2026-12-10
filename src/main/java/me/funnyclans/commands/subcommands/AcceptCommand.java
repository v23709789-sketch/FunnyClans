package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class AcceptCommand implements SubCommand {

    public FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.accept")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length == 0) {
            plugin.sendPrefixedErrorMessage(player, "invalid-argument");
            return;
        }

        String clanName = stripColorCodes(args[0]);

        if (args.length > 1 && args[1].equalsIgnoreCase("отклонить")) {
            plugin.getClanManager().declineInvite(player, clanName);
        } else {
            plugin.getClanManager().acceptInvite(player, clanName);
        }
    }

    private String stripColorCodes(String text) {
        if (text == null) return "";
        return text.replaceAll("&[0-9a-fk-or]", "")
                .replaceAll("§[0-9a-fk-or]", "")
                .trim();
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length == 1) {
            String invitedClanName = plugin.getClanManager().getPlayerInvitations().get(player.getUniqueId());

            if (invitedClanName != null) {
                return List.of(stripColorCodes(invitedClanName));
            } else {
                return new ArrayList<>();
            }
        } else if (args.length == 2) {
            return List.of("отклонить");
        }
        return new ArrayList<>();
    }

    @Override
    public String getSubCommandName() {
        return "accept";
    }
}