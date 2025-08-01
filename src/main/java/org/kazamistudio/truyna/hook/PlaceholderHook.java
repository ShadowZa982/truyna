package org.kazamistudio.truyna.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.kazamistudio.truyna.Truyna;

public class PlaceholderHook extends PlaceholderExpansion {

    private final Truyna plugin;

    public PlaceholderHook(Truyna plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "truyna";
    }

    @Override
    public String getAuthor() {
        return "KazamiStudio";
    }

    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, String identifier) {
        var wantedManager = plugin.getWantedManager();

        switch (identifier.toLowerCase()) {
            case "player":
                if (wantedManager.isWanted()) {
                    var target = Bukkit.getPlayer(wantedManager.getWantedPlayerUUID());
                    return target != null ? target.getName() : "???";
                }
                return "Không có";

            case "time":
                if (!wantedManager.isWanted()) return "00:00";
                long seconds = wantedManager.getTimeLeftSeconds();
                long min = seconds / 60;
                long sec = seconds % 60;
                return String.format("%02d:%02d", min, sec);

            case "reward":
                if (!wantedManager.isWanted()) return "0 VNĐ";

                Player target = Bukkit.getPlayer(wantedManager.getWantedPlayerUUID());
                if (target == null) return "???";

                // Lấy thưởng hiện tại nếu đã lưu
                int reward = wantedManager.getCurrentReward(); // hoặc tính lại nếu bạn không lưu

                // Định dạng kiểu Việt Nam
                java.text.DecimalFormatSymbols symbols = new java.text.DecimalFormatSymbols();
                symbols.setGroupingSeparator('.');
                java.text.DecimalFormat formatter = new java.text.DecimalFormat("#,###", symbols);

                return formatter.format(reward) + " VNĐ";

            default:
                return null;
        }
    }
}