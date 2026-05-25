package me.funnyclans.commands.subcommands;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import me.funnyclans.utils.ColorUtils;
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

        net.md_5.bungee.api.chat.TextComponent acceptBtn = new net.md_5.bungee.api.chat.TextComponent(
                net.md_5.bungee.api.chat.TextComponent.fromLegacyText(ColorUtils.colorize("          &a[ДА]"))
        );
        acceptBtn.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(
                net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/clan delete confirm"
        ));
        acceptBtn.setHoverEvent(new net.md_5.bungee.api.chat.HoverEvent(
                net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT,
                new net.md_5.bungee.api.chat.ComponentBuilder(ColorUtils.colorize("&aДа, удалить клан " + clanName)).create()
        ));

        net.md_5.bungee.api.chat.TextComponent space = new net.md_5.bungee.api.chat.TextComponent(" ");

        net.md_5.bungee.api.chat.TextComponent declineBtn = new net.md_5.bungee.api.chat.TextComponent(
                net.md_5.bungee.api.chat.TextComponent.fromLegacyText(ColorUtils.colorize("&c[НЕТ]"))
        );
        declineBtn.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(
                net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/clan delete cancel"
        ));
        declineBtn.setHoverEvent(new net.md_5.bungee.api.chat.HoverEvent(
                net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT,
                new net.md_5.bungee.api.chat.ComponentBuilder(ColorUtils.colorize("&cНет, не удалять клан " + clanName)).create()
        ));

        player.spigot().sendMessage(acceptBtn, space, declineBtn);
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