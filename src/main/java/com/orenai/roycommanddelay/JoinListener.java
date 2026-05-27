package com.orenai.roycommanddelay;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class JoinListener implements Listener {

    private final RoyCommandDelay plugin;

    public JoinListener(RoyCommandDelay plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String path = "queue." + player.getName().toLowerCase();

        if (plugin.getDataConfig().contains(path)) {
            List<String> commands = plugin.getDataConfig().getStringList(path);
            long delay = plugin.getConfig().getLong("settings.execute-delay-ticks", 20L);

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!player.isOnline()) return;

                    for (String cmd : commands) {
                        String finalCmd = cmd;

                        // Thay thế biến cơ bản %player%
                        finalCmd = finalCmd.replace("%player%", player.getName());

                        // Áp dụng PlaceholderAPI nếu có cài đặt
                        if (plugin.isPapiEnabled()) {
                            finalCmd = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, finalCmd);
                        }

                        // Thực thi lệnh từ Console hệ thống
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCmd);
                    }

                    // Xóa dữ liệu cũ sau khi thực thi thành công
                    plugin.getDataConfig().set(path, null);
                    plugin.saveDataConfig();
                }
            }.runTaskLater(plugin, delay);
        }
    }
}