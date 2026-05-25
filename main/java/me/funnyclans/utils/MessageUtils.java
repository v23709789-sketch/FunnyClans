package me.funnyclans.utils;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MessageUtils {

    public static FunnyClans plugin = FunnyClans.getInstance();

    public static String formatMessage(String message, String... replacements) {
        if (message == null) {
            return "";
        }
        String formattedMessage = message;
        if (replacements != null && replacements.length > 0) {
            for (int i = 0; i < replacements.length; i += 2) {
                if (i + 1 < replacements.length && replacements[i] != null && replacements[i + 1] != null) {
                    formattedMessage = formattedMessage.replace(replacements[i], replacements[i + 1]);
                }
            }
        }
        return formattedMessage;
    }

    public static String getPlayerName(String playerUUID) {
        if (playerUUID == null) return "Unknown";
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(UUID.fromString(playerUUID));
        return offlinePlayer.getName() != null ? offlinePlayer.getName() : "Unknown";
    }

    public static String getClanMembersString(ClanData clan) {
        List<String> memberNames = new ArrayList<>();
        for (String memberUUID : clan.getMemberIds()) {
            memberNames.add(getPlayerName(memberUUID));
        }
        return String.join(", ", memberNames);
    }

    public static String getClanOwnerName(ClanData clan) {
        return getPlayerName(clan.getOwnerId());
    }

    public static String getPvpStatusString(boolean isEnabled) {
        return isEnabled ? "&aВключено" : "&cВыключено";
    }

    public static String getLocationString(Location location) {
        if (location == null) {
            return "Не установлена";
        }
        return location.getWorld().getName() + ", X: " + location.getBlockX() + ", Y: " + location.getBlockY() + ", Z: " + location.getBlockZ() + ", Yaw: " + location.getYaw() + ", Pitch: " + location.getPitch();
    }
}