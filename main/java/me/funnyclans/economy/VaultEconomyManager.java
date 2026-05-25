package me.funnyclans.economy;

import me.funnyclans.FunnyClans;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.UUID;

public class VaultEconomyManager {

    private final FunnyClans plugin;
    private Economy economy = null;

    public VaultEconomyManager(FunnyClans plugin) {
        this.plugin = plugin;
        setupEconomy();
    }

    public boolean setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().severe("Vault plugin not found! Disabling economy features.");
            return false;
        }

        RegisteredServiceProvider<Economy> rsp = Bukkit.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            plugin.getLogger().severe("No economy plugin found! Please install an economy plugin (e.g., EssentialsX, CMI, etc.) and Vault.");
            return false;
        }
        economy = rsp.getProvider();
        plugin.getLogger().info("Vault economy hooked successfully.");
        return economy != null;
    }

    public boolean isEconomyEnabled() {
        return economy != null;
    }

    public double getBalance(Player player) {
        if (!isEconomyEnabled()) return -1.0;
        return economy.getBalance(player);
    }

    public boolean hasEnough(Player player, double amount) {
        if (!isEconomyEnabled()) return false;
        return economy.getBalance(player) >= amount;
    }

    public boolean withdraw(Player player, double amount) {
        if (!isEconomyEnabled()) return false;
        if (!hasEnough(player, amount)) return false;
        EconomyResponse response = economy.withdrawPlayer(player, amount);
        return response.transactionSuccess();
    }

    public boolean depositPlayer(Player player, double amount) {
        if (!isEconomyEnabled()) return false;
        EconomyResponse response = economy.depositPlayer(player, amount);
        return response.transactionSuccess();
    }

    public double getBalance(UUID playerUUID) {
        if (!isEconomyEnabled()) return -1.0;
        OfflinePlayer player = Bukkit.getOfflinePlayer(playerUUID);
        return economy.getBalance(player);
    }

    public boolean addMoney(UUID playerUUID, double amount) {
        if (!isEconomyEnabled()) return false;
        OfflinePlayer player = Bukkit.getOfflinePlayer(playerUUID);
        EconomyResponse response = economy.depositPlayer(player, amount);
        return response.transactionSuccess();
    }

    public boolean withdrawMoney(UUID playerUUID, double amount) {
        if (!isEconomyEnabled()) return false;
        OfflinePlayer player = Bukkit.getOfflinePlayer(playerUUID);
        if (economy.getBalance(player) < amount) {
            return false;
        }
        EconomyResponse response = economy.withdrawPlayer(player, amount);
        return response.transactionSuccess();
    }
}