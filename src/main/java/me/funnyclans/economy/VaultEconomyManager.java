package me.funnyclans.economy;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.UUID;

public class VaultEconomyManager {

    private Economy economy = null;

    public VaultEconomyManager() {
        setupEconomy();
    }

    public void setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return;
        }

        RegisteredServiceProvider<Economy> rsp = Bukkit.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return;
        }
        economy = rsp.getProvider();
    }

    public double getBalance(UUID playerUUID) {
        if (economy == null) return -1.0;
        OfflinePlayer player = Bukkit.getOfflinePlayer(playerUUID);
        return economy.getBalance(player);
    }

    public boolean addMoney(UUID playerUUID, double amount) {
        if (economy == null) return false;
        OfflinePlayer player = Bukkit.getOfflinePlayer(playerUUID);
        EconomyResponse response = economy.depositPlayer(player, amount);
        return response.transactionSuccess();
    }

    public boolean withdrawMoney(UUID playerUUID, double amount) {
        if (economy == null) return false;
        OfflinePlayer player = Bukkit.getOfflinePlayer(playerUUID);
        if (economy.getBalance(player) < amount) {
            return false;
        }
        EconomyResponse response = economy.withdrawPlayer(player, amount);
        return response.transactionSuccess();
    }
}