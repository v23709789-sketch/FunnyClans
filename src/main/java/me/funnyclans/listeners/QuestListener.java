package me.funnyclans.listeners;

import me.funnyclans.FunnyClans;
import me.funnyclans.data.ClanData;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class QuestListener implements Listener {

    private final FunnyClans plugin;

    public QuestListener(FunnyClans plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;
        Player player = event.getPlayer();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        Material block = event.getBlock().getType();
        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("break_blocks")) {
                List<String> blocks = questSection.getStringList("blocks");
                if (blocks.isEmpty() || blocks.contains(block.name())) {
                    plugin.getQuestManager().addProgress(clan, questId, 1);
                }
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.isCancelled()) return;
        Player player = event.getPlayer();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("place_blocks")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Player) return;
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        ClanData clan = plugin.getClanManager().getClanByPlayer(killer.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("kill_mobs")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        ClanData clan = plugin.getClanManager().getClanByPlayer(killer.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("kill_players")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;
        Player player = event.getPlayer();

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("fish_items")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onPlayerEat(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        Material item = event.getItem().getType();
        if (!item.isEdible()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("eat_food")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onCraftItem(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("craft_items")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onBreed(EntityBreedEvent event) {
        if (!(event.getBreeder() instanceof Player player)) return;
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("breed_animals")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onEnchant(EnchantItemEvent event) {
        Player player = event.getEnchanter();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("enchant_items")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onTrade(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof org.bukkit.entity.Villager)) return;
        Player player = event.getPlayer();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("trade_villagers")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onDrinkPotion(PlayerItemConsumeEvent event) {
        if (event.getItem().getType() != Material.POTION) return;
        Player player = event.getPlayer();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("drink_potions")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onShear(PlayerShearEntityEvent event) {
        Player player = event.getPlayer();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("shear_sheep")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onMilk(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() != Material.BUCKET) return;
        if (!(event.getRightClicked() instanceof org.bukkit.entity.Cow)) return;

        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("milk_cows")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onTame(EntityTameEvent event) {
        if (!(event.getOwner() instanceof Player player)) return;
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("tame_animals")) {
                plugin.getQuestManager().addProgress(clan, questId, 1);
            }
        }
    }

    @EventHandler
    public void onSmelt(FurnaceExtractEvent event) {
        Player player = event.getPlayer();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        int amount = event.getItemAmount();
        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("smelt_items")) {
                plugin.getQuestManager().addProgress(clan, questId, amount);
            }
        }
    }

    @EventHandler
    public void onXpGain(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        ClanData clan = plugin.getClanManager().getClanByPlayer(player.getUniqueId().toString());
        if (clan == null || clan.getActiveQuests().isEmpty()) return;

        int amount = event.getAmount();
        for (String questId : new ArrayList<>(clan.getActiveQuests())) {
            var questSection = plugin.getQuestManager().getQuestConfig().getConfigurationSection("quests." + questId);
            if (questSection == null) continue;

            String type = questSection.getString("type", "");
            if (type.equals("collect_xp")) {
                plugin.getQuestManager().addProgress(clan, questId, amount);
            }
        }
    }
}