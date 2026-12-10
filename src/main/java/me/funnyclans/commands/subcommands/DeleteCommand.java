package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class DeleteCommand implements SubCommand {

    public FunnyClans plugin = FunnyClans.getInstance();

    @Override
    public void execute(Player player, String[] args) {
        if (!player.hasPermission("funnyclans.clan.delete")) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null) {
            plugin.sendPrefixedErrorMessage(player, "you-are-not-in-clan");
            return;
        }

        if (!clan.getOwnerId().equals(player.getUniqueId().toString())) {
            plugin.sendPrefixedErrorMessage(player, "no-permission");
            return;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("confirm")) {
            String clanName = clan.getClanName();
            plugin.getClanManager().deleteClan(clanName);
            plugin.sendPrefixedMessage(player, "clan-delete-success");
            return;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("cancel")) {
            plugin.sendPrefixedMessage(player, "clan-delete-cancelled",
                    "{clan}", clan.getClanName());
            return;
        }

        String clanName = clan.getClanName();

        plugin.sendPrefixedMessage(player, "clan-delete-confirm",
                "{clan}", clanName);

        Component acceptBtn = ColorUtils.toComponent("          &a[ДА]")
                .clickEvent(ClickEvent.runCommand("/clan delete confirm"))
                .hoverEvent(HoverEvent.showText(ColorUtils.toComponent("&aДа, удалить клан " + clanName)));

        Component space = Component.text(" ");

        Component declineBtn = ColorUtils.toComponent("&c[НЕТ]")
                .clickEvent(ClickEvent.runCommand("/clan delete cancel"))
                .hoverEvent(HoverEvent.showText(ColorUtils.toComponent("&cНет, не удалять клан " + clanName)));

        player.sendMessage(acceptBtn.append(space).append(declineBtn));
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return new ArrayList<>();
    }

    @Override
    public String getSubCommandName() {
        return "delete";
    }
}