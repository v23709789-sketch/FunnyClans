package me.funnyclans.utils;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;

import java.util.Map;
import java.util.UUID;

public class PlaceholderUtils {

    public static String replaceClanPlaceholders(String text, ClanData clan) {
        if (text == null) return "";

        FunnyClans plugin = FunnyClans.getInstance();

        if (clan == null) {
            return text.replace("{clan}", "N/A")
                    .replace("{clan_name}", "N/A")
                    .replace("{leader}", "N/A")
                    .replace("{owner}", "N/A")
                    .replace("{level}", "N/A")
                    .replace("{clan_level}", "N/A")
                    .replace("{points}", "N/A")
                    .replace("{clan_points}", "N/A")
                    .replace("{gpoints}", "N/A")
                    .replace("{members_count}", "N/A")
                    .replace("{clan_members_count}", "N/A")
                    .replace("{balance}", "N/A")
                    .replace("{clan_balance}", "N/A")
                    .replace("{pvp_status}", "N/A")
                    .replace("{base}", "N/A")
                    .replace("{home}", "N/A")
                    .replace("{glow_color}", "N/A")
                    .replace("{required_points}", "N/A")
                    .replace("{upgrade_cost}", "N/A")
                    .replace("{balance_limit}", "N/A")
                    .replace("{home_points}", "N/A")
                    .replace("{max_bases}", "N/A")
                    .replace("{storage_slots}", "N/A")
                    .replace("{max_members}", "N/A");
        }

        String leaderName = "N/A";
        try {
            UUID ownerUUID = UUID.fromString(clan.getOwnerId());
            OfflinePlayer owner = Bukkit.getOfflinePlayer(ownerUUID);
            leaderName = owner.getName() != null ? owner.getName() : "N/A";
        } catch (Exception ignored) {}

        String baseLocation = "Не установлена";
        if (!clan.getBases().isEmpty()) {
            Map.Entry<String, Location> firstBase = clan.getBases().entrySet().iterator().next();
            baseLocation = firstBase.getKey();
        }

        String pvpStatus = clan.isPvpWithAllies() ? "§aВключено" : "§cВыключено";

        String glowColorName = clan.getGlowColor();
        if (glowColorName == null || glowColorName.equalsIgnoreCase("NONE")) {
            glowColorName = "§cНет";
        } else {
            glowColorName = plugin.getGlowManager().getColorDisplayName(glowColorName);
        }

        int requiredPoints = plugin.getConfigManager().getUpgradePoints(clan.getLevel());
        int maxMembers = plugin.getConfigManager().getMaxClanMembers(clan.getLevel());
        int maxBalance = plugin.getConfigManager().getMaxBalanceCapacity(clan.getLevel());
        int maxBases = plugin.getConfigManager().getMaxBases(clan.getLevel());
        int storageSlots = plugin.getConfigManager().getStorageSlots(clan.getLevel());

        return text.replace("{clan}", clan.getClanName())
                .replace("{clan_name}", clan.getClanName())
                .replace("{leader}", leaderName)
                .replace("{owner}", leaderName)
                .replace("{level}", String.valueOf(clan.getLevel()))
                .replace("{clan_level}", String.valueOf(clan.getLevel()))
                .replace("{points}", String.valueOf(clan.getPoints()))
                .replace("{clan_points}", String.valueOf(clan.getPoints()))
                .replace("{gpoints}", String.valueOf(clan.getGPoints()))
                .replace("{members_count}", String.valueOf(clan.getMemberIds().size()))
                .replace("{clan_members_count}", String.valueOf(clan.getMemberIds().size()))
                .replace("{balance}", String.format("%.2f", clan.getBalance()))
                .replace("{clan_balance}", String.format("%.2f", clan.getBalance()))
                .replace("{pvp_status}", pvpStatus)
                .replace("{base}", baseLocation)
                .replace("{home}", baseLocation)
                .replace("{glow_color}", glowColorName)
                .replace("{required_points}", String.valueOf(requiredPoints))
                .replace("{upgrade_cost}", String.valueOf(requiredPoints))
                .replace("{balance_limit}", String.valueOf(maxBalance))
                .replace("{home_points}", String.valueOf(maxBases))
                .replace("{max_bases}", String.valueOf(maxBases))
                .replace("{storage_slots}", String.valueOf(storageSlots))
                .replace("{max_members}", String.valueOf(maxMembers));
    }
}