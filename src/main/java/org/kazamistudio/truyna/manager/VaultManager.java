package org.kazamistudio.truyna.manager;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.kazamistudio.truyna.Truyna;

public class VaultManager {

    private final Truyna plugin;
    private Economy economy;

    public VaultManager(Truyna plugin) {
        this.plugin = plugin;
        setupEconomy();
    }

    private boolean setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().severe("Vault không được tìm thấy! Plugin sẽ không hoạt động đúng.");
            return false;
        }

        RegisteredServiceProvider<Economy> provider = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (provider != null) {
            economy = provider.getProvider();
        }

        return economy != null;
    }

    public boolean give(Player player, double amount) {
        if (economy == null) return false;
        economy.depositPlayer(player, amount);
        return true;
    }

    public boolean has(Player player, double amount) {
        if (economy == null) return false;
        return economy.has(player, amount);
    }

    public boolean take(Player player, double amount) {
        if (economy == null) return false;
        economy.withdrawPlayer(player, amount);
        return true;
    }

    public Economy getEconomy() {
        return economy;
    }
}