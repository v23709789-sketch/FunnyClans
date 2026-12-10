package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.MessageUtils;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ListCommand implements SubCommand {

    private final FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.list")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        Map<String, ClanData> clans = plugin.getClanManager().getClans();
        List<String> clanListItems = new ArrayList<>();

        if (!clans.isEmpty()) {
            for (Map.Entry<String, ClanData> entry : clans.entrySet()) {
                String clanName = entry.getKey();
                int memberCount = entry.getValue().getMemberIds().size();
                String clanItem = MessageUtils.formatMessage(plugin.getMessageManager().getMessage("clan-list-item"),
                        "{clan}", clanName,
                        "{members_count}", String.valueOf(memberCount));
                clanListItems.add(clanItem);
            }
        }

        String clanList = String.join("\n", clanListItems);
        if (clanList.isEmpty()) {
            clanList = plugin.getMessageManager().getMessage("clan-list-no-clans");
        }

        plugin.sendMultilineMessage(player, plugin.getMessageManager().getStringList("clan-list"),
                "{clan_list}", clanList
        );
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return new ArrayList<>();
    }

    @Override
    public String getSubCommandName() {
        return "list";
    }
}