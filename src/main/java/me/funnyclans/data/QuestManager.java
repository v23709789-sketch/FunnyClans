package me.funnyclans.data;

import me.funnyclans.FunnyClans;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;

public class QuestManager {

    private final FunnyClans plugin;
    private YamlConfiguration questConfig;
    private final Random random = new Random();

    public QuestManager(FunnyClans plugin) {
        this.plugin = plugin;
        loadQuestConfig();
    }

    public void loadQuestConfig() {
        File questFile = new File(plugin.getDataFolder(), "quest.yml");
        if (!questFile.exists()) {
            plugin.saveResource("quest.yml", false);
        }
        questConfig = YamlConfiguration.loadConfiguration(questFile);
    }

    public void checkAndResetQuests(ClanData clan) {
        long now = System.currentTimeMillis() / 1000;
        int updateInterval = questConfig.getInt("update-interval", 86400);

        if (clan.getQuestResetTime() == 0 || (now - clan.getQuestResetTime()) >= updateInterval) {
            resetQuests(clan);
        }
    }

    public void resetQuests(ClanData clan) {
        clan.getActiveQuests().clear();
        clan.getQuestProgress().clear();

        ConfigurationSection questsSection = questConfig.getConfigurationSection("quests");
        if (questsSection == null) return;

        List<String> questKeys = new ArrayList<>(questsSection.getKeys(false));
        Collections.shuffle(questKeys, random);

        int questsPerDay = questConfig.getInt("quests-per-day", 3);
        int count = Math.min(questsPerDay, questKeys.size());

        for (int i = 0; i < count; i++) {
            clan.getActiveQuests().add(questKeys.get(i));
            clan.getQuestProgress().put(questKeys.get(i), 0);
        }

        clan.setQuestResetTime(System.currentTimeMillis() / 1000);
        plugin.getDatabaseManager().saveClan(clan);
    }

    public boolean addProgress(ClanData clan, String questId, int amount) {
        checkAndResetQuests(clan);

        ConfigurationSection questSection = questConfig.getConfigurationSection("quests." + questId);
        if (questSection == null) return false;

        String type = questSection.getString("type", "");
        int required = questSection.getInt("amount", 1);
        int current = clan.getQuestProgress().getOrDefault(questId, 0);
        int newProgress = Math.min(current + amount, required);
        clan.getQuestProgress().put(questId, newProgress);

        if (newProgress >= required && current < required) {
            int reward = questSection.getInt("reward", 0);
            clan.addGPoints(reward);
            plugin.getDatabaseManager().saveClan(clan);

            String questName = questSection.getString("display_name", questId);
            for (String memberId : clan.getMemberIds()) {
                org.bukkit.entity.Player member = org.bukkit.Bukkit.getPlayer(java.util.UUID.fromString(memberId));
                if (member != null && member.isOnline()) {
                    plugin.sendPrefixedMessage(member, "quest-completed",
                            "{quest}", questName,
                            "{reward}", String.valueOf(reward));
                }
            }

            return true;
        }

        return false;
    }

    public Map<String, Object> getQuestDisplayData(String questId, ClanData clan) {
        Map<String, Object> data = new HashMap<>();
        ConfigurationSection questSection = questConfig.getConfigurationSection("quests." + questId);
        if (questSection == null) return data;

        int amount = questSection.getInt("amount", 1);
        int progress = clan.getQuestProgress().getOrDefault(questId, 0);
        int reward = questSection.getInt("reward", 0);

        data.put("amount", amount);
        data.put("progress", progress);
        data.put("reward", reward);
        data.put("display_name", questSection.getString("display_name", questId));
        data.put("material", questSection.getString("material", "PAPER"));
        data.put("lore", questSection.getStringList("lore"));
        data.put("completed", progress >= amount);

        return data;
    }

    public YamlConfiguration getQuestConfig() {
        return questConfig;
    }
}