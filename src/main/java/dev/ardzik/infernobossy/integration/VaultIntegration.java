package dev.ardzik.infernobossy.integration;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class VaultIntegration {
    private Economy economy = null;

    public VaultIntegration() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return;
        }
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return;
        }
        economy = rsp.getProvider();
    }

    public boolean isEnabled() {
        return economy != null;
    }

    public void giveMoney(Player player, double amount) {
        if (isEnabled() && amount > 0) {
            economy.depositPlayer(player, amount);
        }
    }
}