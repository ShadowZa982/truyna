package org.kazamistudio.truyna;

import net.citizensnpcs.api.CitizensAPI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;
import org.kazamistudio.truyna.command.WantedCommand;
import org.kazamistudio.truyna.hook.PlaceholderHook;
import org.kazamistudio.truyna.listener.PlayerKillListener;
import org.kazamistudio.truyna.manager.VaultManager;
import org.kazamistudio.truyna.manager.WantedManager;

public class Truyna extends JavaPlugin {

    private static Truyna instance;
    private WantedManager wantedManager;
    private VaultManager vaultManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        this.vaultManager = new VaultManager(this);
        this.wantedManager = new WantedManager(this);

        getCommand("truyna").setExecutor(new WantedCommand(this));
        getCommand("truyna").setTabCompleter(new WantedCommand(this));
        Bukkit.getPluginManager().registerEvents(new PlayerKillListener(this), this);

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new PlaceholderHook(this).register();
            getLogger().info("PlaceholderAPI đã được hook thành công.");
        }

        Bukkit.getScheduler().runTask(this, () -> {
            if (!Bukkit.getPluginManager().isPluginEnabled("Citizens") || !CitizensAPI.hasImplementation()) {
                getLogger().warning("Citizens plugin is not loaded or not initialized!");
                return;
            }

            getLogger().info("Citizens đã sẵn sàng.");
        });

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (!wantedManager.isWanted()) {
                wantedManager.startRandomWanted(); // ví dụ: truy nã trong 1 giờ
            }
        }, 20 * 10, 20 * 60 * 60 * 24); // chạy mỗi 24 giờ

        logStartupMessage(true);
    }

    @Override
    public void onDisable() {
        logStartupMessage(false);
    }

    public static Truyna getInstance() {
        return instance;
    }

    public WantedManager getWantedManager() {
        return wantedManager;
    }

    public VaultManager getVaultManager() {
        return vaultManager;
    }

    private void logStartupMessage(boolean enable) {
        if (enable) {
            logWithColor("&b========== &fKazami Studio &b==========");
            logWithColor("&7[&a✔&7] &fPlugin: &b" + getDescription().getName());
            logWithColor("&7[&a✔&7] &fVersion: &a" + getDescription().getVersion());
            logWithColor("&7[&a✔&7] &fAuthor: &eKazami Studio");
            logWithColor("&7[&a✔&7] &fDiscord: &9https://discord.gg/kQsg6JyT");
            logWithColor("&7[&a✔&7] &6Truy Nã đã được bật!");
            logWithColor("&b=====================================");
        } else {
            logWithColor("&c[Truy Nã] Plugin đã tắt.");
        }
    }

    private void logWithColor(String msg) {
        getServer().getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', msg));
    }
}