package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ClanDeleter {

    private final FunnyClans plugin;
    private final ClanManager clanManager;

    public ClanDeleter(FunnyClans plugin, ClanManager clanManager) {
        this.plugin = plugin;
        this.clanManager = clanManager;
    }

    public void deleteClan(String clanName) {
        ClanData clan = clanManager.getClan(clanName);
        if (clan == null) {
            return;
        }

        plugin.getGlowManager().clearAllCachesForClan(clan);

        for (String memberId : clan.getMemberIds()) {
            Player member = Bukkit.getPlayer(UUID.fromString(memberId));
            if (member != null && member.isOnline()) {
                for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                    plugin.getGlowManager().sendRealArmorPacket(onlinePlayer, member);
                }
            }
        }

        clanManager.getClanPointsHandler().removePendingPoints(clan.getUniqueId());
        clanManager.removeClanFromMemory(clan);
        plugin.getDatabaseManager().deleteClan(clanName);
    }
}