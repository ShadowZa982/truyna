package org.kazamistudio.truyna.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.kazamistudio.truyna.Truyna;
import org.kazamistudio.truyna.manager.WantedManager;

public class PlayerKillListener implements Listener {

    private final Truyna plugin;

    public PlayerKillListener(Truyna plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        WantedManager wantedManager = plugin.getWantedManager();

        if (!wantedManager.isWanted()) return;

        if (victim.getUniqueId().equals(wantedManager.getWantedPlayerUUID())) {
            wantedManager.endWanted(killer);
        }
    }
}