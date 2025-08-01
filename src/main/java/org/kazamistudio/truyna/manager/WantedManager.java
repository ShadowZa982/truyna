package org.kazamistudio.truyna.manager;

import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.citizensnpcs.trait.SkinTrait;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.entity.EntityType;
import org.bukkit.scheduler.BukkitRunnable;
import org.kazamistudio.truyna.Truyna;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WantedManager {

    private final Truyna plugin;
    private UUID wantedPlayer;
    private long endTime;
    private NPC wantedNPC;
    private NPCRegistry npcRegistry;
    private List<ArmorStand> holograms = new ArrayList<>();
    private ArmorStand timeLine; // dòng thời gian riêng
    private int currentReward = 0;

    public WantedManager(Truyna plugin) {
        this.plugin = plugin;

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (Bukkit.getPluginManager().isPluginEnabled("Citizens") && CitizensAPI.hasImplementation()) {
                this.npcRegistry = CitizensAPI.getNPCRegistry();
                plugin.getLogger().info("Đã lấy NPCRegistry thành công.");
            } else {
                plugin.getLogger().warning("Không thể lấy NPCRegistry. Citizens chưa sẵn sàng.");
            }
        }, 1L);
    }

    public void startWanted(Player player, long durationInSeconds) {
        if (isWanted()) {
            player.sendMessage("§cĐã có người bị truy nã!");
            return;
        }

        this.wantedPlayer = player.getUniqueId();
        this.endTime = System.currentTimeMillis() + durationInSeconds * 1000;

        spawnNPC(player);
        playStartSound();

        Bukkit.broadcastMessage("§c[TRUY NÃ] §e" + player.getName() + " đang bị truy nã! Phần thưởng: §6" + getFormattedReward());

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!isWanted()) {
                    cancel();
                    return;
                }

                updateTimeLine();

                if (System.currentTimeMillis() >= endTime) {
                    endWanted(null);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
        int ticksPlayed = player.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE);
        int hoursPlayed = ticksPlayed / (20 * 60 * 60);
        int min = hoursPlayed * 1000;
        int max = hoursPlayed * 2000;
        currentReward = (int) (Math.random() * (max - min + 1)) + min;

    }

    public void endWanted(Player killer) {
        Player wanted = Bukkit.getPlayer(wantedPlayer);
        if (wanted == null) return;

        if (killer != null) {
            plugin.getVaultManager().give(killer, currentReward);
            Bukkit.broadcastMessage("§a[TRUY NÃ] §e" + killer.getName() + " đã hạ gục §c" + wanted.getName() + " §evà nhận được §6" + getFormattedReward());
            killer.playSound(killer.getLocation(), Sound.valueOf(plugin.getConfig().getString("sound.kill")), 1, 1);
        } else {
            Bukkit.broadcastMessage("§7[TRUY NÃ] Hết thời gian, không ai hạ gục được " + wanted.getName() + ".");
            showSearchingHologram();
        }

        removeNPC();
        this.wantedPlayer = null;
        this.endTime = 0;
    }

    public boolean isWanted() {
        return wantedPlayer != null;
    }

    public UUID getWantedPlayerUUID() {
        return wantedPlayer;
    }

    public long getTimeLeftSeconds() {
        return (endTime - System.currentTimeMillis()) / 1000;
    }

    public void onPlayerKilled(Player victim, Player killer) {
        if (victim.getUniqueId().equals(wantedPlayer)) {
            endWanted(killer);
        }
    }

    private void spawnHologram(Location location, String... lines) {
        removeHologram();

        double y = 0.25;
        for (int i = lines.length - 1; i >= 0; i--) {
            Location holoLoc = location.clone().add(0, y, 0);
            ArmorStand armorStand = (ArmorStand) location.getWorld().spawnEntity(holoLoc, EntityType.ARMOR_STAND);

            armorStand.setVisible(false);
            armorStand.setGravity(false);
            armorStand.setMarker(true);
            armorStand.setCustomName(ChatColor.translateAlternateColorCodes('&', lines[i]));
            armorStand.setCustomNameVisible(true);

            if (i == 0) {
                timeLine = armorStand; // dòng đầu là thời gian (hiển thị cuối cùng vì vẽ từ dưới lên)
            } else {
                holograms.add(armorStand);
            }

            y += 0.25;
        }
    }


    private void spawnNPC(Player target) {
        Location loc = getConfiguredLocation().clone();

        removeNPC();
        removeHologram();

        wantedNPC = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, target.getName());

        wantedNPC.getOrAddTrait(SkinTrait.class).setSkinName(target.getName());

        wantedNPC.spawn(loc);

        wantedNPC.setName("§c⚠ TRUY NÃ: §e" + target.getName() + " §cNgay");

        spawnHologram(loc.add(0, 2.0, 0),
                "§c⚠ TRUY NÃ ⚠",
                "§e" + target.getName(),
                "§fPhần thưởng: §6" + getFormattedReward()
        );
    }

    private void removeNPC() {
        if (wantedNPC != null) {
            if (wantedNPC.isSpawned()) {
                wantedNPC.despawn();
            }
            CitizensAPI.getNPCRegistry().deregister(wantedNPC);
            wantedNPC = null;
        }
    }

    private void removeHologram() {
        for (ArmorStand as : holograms) {
            if (as != null && !as.isDead()) {
                as.remove();
            }
        }
        holograms.clear();

        // Xoá timeLine nếu tồn tại
        if (timeLine != null && !timeLine.isDead()) {
            timeLine.remove();
            timeLine = null;
        }
    }


    private void updateTimeLine() {
        if (timeLine != null && !timeLine.isDead()) {
            timeLine.setCustomName("§fThời gian: §a" + getFormattedTimeLeft());
        }
    }


    public void startRandomWanted() {
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        players.removeIf(p -> p.isOp() || p.hasPermission("wanted.exclude"));

        if (players.isEmpty()) {
            Bukkit.getLogger().warning("[TruyNa] Không có người chơi hợp lệ.");
            return;
        }

        Player randomPlayer = players.get((int) (Math.random() * players.size()));
        long duration = plugin.getConfig().getLong("wanted.duration", 600);
        startWanted(randomPlayer, duration);
    }

    private void showSearchingHologram() {
        removeNPC(); // thêm dòng này để xóa NPC cũ nếu còn
        removeHologram();

        Location loc = getConfiguredLocation().clone().add(0, 2.0, 0);
        spawnHologram(loc,
                "§7⛔ ĐANG TÌM KIẾM",
                "§7Không rõ danh tính",
                "§fPhần thưởng: §6???"
        );
    }

    private void playStartSound() {
        String sound = plugin.getConfig().getString("sound.start");
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), Sound.valueOf(sound), 1, 1);
        }
    }

    private String getFormattedTimeLeft() {
        long seconds = getTimeLeftSeconds();
        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;
        return String.format("%02d:%02d", minutes, remainingSeconds);
    }

    private String getFormattedReward() {
        Player player = Bukkit.getPlayer(wantedPlayer);
        if (player == null) return "0 VNĐ";

        int ticksPlayed = player.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE);
        int hoursPlayed = ticksPlayed / (20 * 60 * 60); // 20 ticks * 60s * 60m = ticks per hour

        // Random phần thưởng trong khoảng từ 1000 * giờ chơi đến 2000 * giờ chơi
        int min = hoursPlayed * 1000;
        int max = hoursPlayed * 2000;
        int reward = (int) (Math.random() * (max - min + 1)) + min;

        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat formatter = new DecimalFormat("#,###", symbols);
        return formatter.format(reward) + " VNĐ";
    }


    private Location getConfiguredLocation() {
        String world = plugin.getConfig().getString("entity.location.world");
        double x = plugin.getConfig().getDouble("entity.location.x");
        double y = plugin.getConfig().getDouble("entity.location.y");
        double z = plugin.getConfig().getDouble("entity.location.z");
        return new Location(Bukkit.getWorld(world), x, y, z);
    }

    public int getCurrentReward() {
        return currentReward;
    }

}
