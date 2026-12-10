package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.MessageUtils;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class InfoCommand implements SubCommand {

    public FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.info")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        String ownerName = MessageUtils.getPlayerName(clan.getOwnerId());
        String membersString = MessageUtils.getClanMembersString(clan);
        String baseString = clan.getBases().isEmpty() ? "Не установлена" : clan.getBases().keySet().iterator().next();

        plugin.sendMultilineMessage(player, "clan-info",
                "{clan}", clan.getClanName(),
                "{leader}", ownerName,
                "{members_count}", String.valueOf(clan.getMemberIds().size()),
                "{members}", membersString,
                "{balance}", String.format("%.2f", clan.getBalance()),
                "{pvp_status}", MessageUtils.getPvpStatusString(clan.isPvpWithAllies()),
                "{base}", baseString);
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getSubCommandName() {
        return "info";
    }
}