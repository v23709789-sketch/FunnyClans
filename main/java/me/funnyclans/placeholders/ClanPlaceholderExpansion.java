package me.funnyclans.placeholders;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ClanPlaceholderExpansion extends PlaceholderExpansion {

    private final FunnyClans plugin;
    private final Map<String, List<ClanData>> sortedClansCache = new ConcurrentHashMap<>();
    private long lastCacheUpdate = 0;
    private static final long CACHE_DURATION = 5000;

    public ClanPlaceholderExpansion(FunnyClans plugin) {
        this.plugin = plugin;
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::updateCache, 0L, 100L);
    }

    private void updateCache() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastCacheUpdate < CACHE_DURATION) {
            return;
        }

        Map<String, ClanData> clans = plugin.getClanManager().getClans();
        List<ClanData> clanList = new ArrayList<>(clans.values());

        List<ClanData> pointsSorted = new ArrayList<>(clanList);
        pointsSorted.sort((c1, c2) -> Integer.compare(c2.getPoints(), c1.getPoints()));
        sortedClansCache.put("points", pointsSorted);

        List<ClanData> balanceSorted = new ArrayList<>(clanList);
        balanceSorted.sort((c1, c2) -> Double.compare(c2.getBalance(), c1.getBalance()));
        sortedClansCache.put("balance", balanceSorted);

        List<ClanData> levelSorted = new ArrayList<>(clanList);
        levelSorted.sort((c1, c2) -> {
            int levelCompare = Integer.compare(c2.getLevel(), c1.getLevel());
            if (levelCompare == 0) {
                return Integer.compare(c2.getPoints(), c1.getPoints());
            }
            return levelCompare;
        });
        sortedClansCache.put("level", levelSorted);

        List<ClanData> membersSorted = new ArrayList<>(clanList);
        membersSorted.sort((c1, c2) -> Integer.compare(c2.getMemberIds().size(), c1.getMemberIds().size()));
        sortedClansCache.put("members", membersSorted);

        lastCacheUpdate = currentTime;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "funnyclans";
    }

    @Override
    public @NotNull String getAuthor() {
        return plugin.getDescription().getAuthors().toString();
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer offlinePlayer, @NotNull String params) {
        if (offlinePlayer != null) {
            Player player = offlinePlayer.getPlayer();
            if (player != null) {
                ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());

                switch (params.toLowerCase()) {
                    case "clan_name":
                        return clan != null ? clan.getClanName() : plugin.getMessageManager().getMessage("no-clan");
                    case "clan_level":
                        return clan != null ? String.valueOf(clan.getLevel()) : "0";
                    case "clan_points":
                        return clan != null ? String.valueOf(clan.getPoints()) : "0";
                    case "clan_balance":
                        return clan != null ? String.format("%.2f", clan.getBalance()) : "0.00";
                    case "clan_members_count":
                        return clan != null ? String.valueOf(clan.getMemberIds().size()) : "0";
                    case "clan_rank":
                        return clan != null ? clan.getPlayerRank(player.getUniqueId().toString()) : "NONE";
                    case "clan_owner":
                        return clan != null ? (clan.getOwnerId().equals(player.getUniqueId().toString()) ? "Да" : "Нет") : "Нет";
                }
            }
        }

        if (params.startsWith("top_")) {
            return handleTopPlaceholders(params);
        }

        if (params.equalsIgnoreCase("total_clans")) {
            return String.valueOf(plugin.getClanManager().getClans().size());
        }

        if (params.equalsIgnoreCase("total_players_in_clans")) {
            int total = 0;
            for (ClanData clan : plugin.getClanManager().getClans().values()) {
                total += clan.getMemberIds().size();
            }
            return String.valueOf(total);
        }

        return null;
    }

    private String handleTopPlaceholders(String params) {
        String[] args = params.split("_");

        if (args.length < 3) {
            return null;
        }

        String type = args[1].toLowerCase();
        String what = args[2].toLowerCase();

        List<ClanData> sortedClans = sortedClansCache.getOrDefault(type, Collections.emptyList());

        int position;
        try {
            if (args.length >= 4) {
                position = Integer.parseInt(args[3]);
            } else {
                position = 1;
            }
        } catch (NumberFormatException e) {
            position = 1;
        }

        if (position < 1 || position > sortedClans.size()) {
            return what.equals("position") ? String.valueOf(position) : "---";
        }

        ClanData clan = sortedClans.get(position - 1);

        switch (what) {
            case "name":
                return clan.getClanName();
            case "value":
                switch (type) {
                    case "points":
                        return String.valueOf(clan.getPoints());
                    case "balance":
                        return String.format("%.2f", clan.getBalance());
                    case "level":
                        return String.valueOf(clan.getLevel());
                    default:
                        return "0";
                }
            case "position":
                return String.valueOf(position);
            case "owner":
                return getPlayerName(clan.getOwnerId());
            case "members":
                return String.valueOf(clan.getMemberIds().size());
            default:
                return null;
        }
    }

    private String getPlayerName(String playerId) {
        try {
            UUID uuid = UUID.fromString(playerId);
            OfflinePlayer offlinePlayer = plugin.getServer().getOfflinePlayer(uuid);
            return offlinePlayer.getName() != null ? offlinePlayer.getName() : "Unknown";
        } catch (IllegalArgumentException e) {
            return "Unknown";
        }
    }

    @Override
    public @NotNull List<String> getPlaceholders() {
        return Arrays.asList(
                "funnyclans_clan_name",
                "funnyclans_clan_level",
                "funnyclans_clan_points",
                "funnyclans_clan_balance",
                "funnyclans_clan_members_count",
                "funnyclans_clan_rank",
                "funnyclans_clan_owner",
                "funnyclans_total_clans",
                "funnyclans_total_players_in_clans",
                "funnyclans_top_points_name_1",
                "funnyclans_top_points_value_1",
                "funnyclans_top_points_position_1",
                "funnyclans_top_points_owner_1",
                "funnyclans_top_points_members_1",
                "funnyclans_top_balance_name_1",
                "funnyclans_top_balance_value_1",
                "funnyclans_top_level_name_1",
                "funnyclans_top_level_value_1",
                "funnyclans_top_members_name_1",
                "funnyclans_top_members_value_1"
        );
    }
}