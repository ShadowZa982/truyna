package org.kazamistudio.truyna.command;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.kazamistudio.truyna.Truyna;
import org.kazamistudio.truyna.manager.WantedManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class WantedCommand implements CommandExecutor, TabCompleter {

    private final Truyna plugin;

    public WantedCommand(Truyna plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!sender.hasPermission("truyna.admin")) {
            sender.sendMessage("§cBạn không có quyền sử dụng lệnh này.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§eSử dụng: /truyna <player>, /truyna reload /truyna setspawn, /truyna random");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            sender.sendMessage("§a[TruyNa] Đã reload cấu hình.");
            return true;
        }

        if (args[0].equalsIgnoreCase("setspawn")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("§cChỉ người chơi mới có thể sử dụng lệnh này.");
                return true;
            }

            Player player = (Player) sender;
            plugin.getConfig().set("entity.location.world", player.getWorld().getName());
            plugin.getConfig().set("entity.location.x", player.getLocation().getX());
            plugin.getConfig().set("entity.location.y", player.getLocation().getY());
            plugin.getConfig().set("entity.location.z", player.getLocation().getZ());
            plugin.saveConfig();

            player.sendMessage("§aĐã lưu vị trí spawn entity truy nã tại vị trí hiện tại.");
            return true;
        }

        if (args[0].equalsIgnoreCase("random")) {
            plugin.getWantedManager().startRandomWanted(); // Lấy thời gian từ config bên trong luôn
            sender.sendMessage("§aĐã bắt đầu truy nã ngẫu nhiên!");
            return true;
        }


        Player target = Bukkit.getPlayer(args[0]);
        if (target == null || !target.isOnline()) {
            sender.sendMessage("§cKhông tìm thấy người chơi " + args[0]);
            return true;
        }

        WantedManager manager = plugin.getWantedManager();

        if (manager.isWanted()) {
            sender.sendMessage("§cĐã có người đang bị truy nã: §e" + Bukkit.getPlayer(manager.getWantedPlayerUUID()).getName());
            return true;
        }

        long duration = plugin.getConfig().getLong("settings.wanted-time", 3600);
        manager.startWanted(target, duration);
        sender.sendMessage("§aĐã truy nã " + target.getName() + " trong " + duration + " giây.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("truyna.admin")) return Collections.emptyList();

        if (args.length == 1) {
            List<String> subcommands = new ArrayList<>();
            subcommands.add("reload");
            subcommands.add("setspawn");
            subcommands.add("random");

            subcommands.addAll(Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .collect(Collectors.toList()));

            return subcommands.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }
}
