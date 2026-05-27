package com.orenai.roycommanddelay;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RCDCommand implements CommandExecutor, TabCompleter {

    private final RoyCommandDelay plugin;

    public RCDCommand(RoyCommandDelay plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String prefix = ColorUtils.colorize(plugin.getMessageConfig().getString("prefix"));

        if (!sender.hasPermission("roycommanddelay.admin")) {
            sender.sendMessage(prefix + ColorUtils.colorize(plugin.getMessageConfig().getString("no-permission")));
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
            List<String> infoMsgs = plugin.getMessageConfig().getStringList("info-message");
            for (String msg : infoMsgs) {
                sender.sendMessage(ColorUtils.colorize(msg));
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPluginConfigs();
            sender.sendMessage(prefix + ColorUtils.colorize(plugin.getMessageConfig().getString("reload-success")));
            return true;
        }

        if (args[0].equalsIgnoreCase("command")) {
            if (args.length < 3) {
                sender.sendMessage(prefix + ColorUtils.colorize(plugin.getMessageConfig().getString("invalid-syntax")));
                return true;
            }

            String targetName = args[1];

            if (plugin.isPapiEnabled()) {
                // Nếu người gửi lệnh là một người chơi, PAPI sẽ dịch placeholder theo thông tin của người đó.
                // Nếu là Console gửi, PAPI sẽ dịch theo dạng non-player placeholder.
                Player playerSender = (sender instanceof Player) ? (Player) sender : null;
                targetName = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(playerSender, targetName);
            }

            // Ghép nối các tham số sau thành một chuỗi lệnh hoàn chỉnh
            StringBuilder sb = new StringBuilder();
            for (int i = 2; i < args.length; i++) {
                sb.append(args[i]).append(" ");
            }
            String targetCommand = sb.toString().trim();

            Player targetPlayer = Bukkit.getPlayerExact(targetName);

            if (targetPlayer != null && targetPlayer.isOnline()) {
                // Người chơi đang online -> Thực thi ngay lập tức qua Console
                String finalCmd = targetCommand;
                if (plugin.isPapiEnabled()) {
                    finalCmd = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(targetPlayer, finalCmd);
                }
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCmd);

                String successMsg = plugin.getMessageConfig().getString("command-added").replace("%player%", targetName);
                sender.sendMessage(prefix + ColorUtils.colorize(successMsg));
            } else {
                // Người chơi offline -> Lưu vào data.yml theo Tên đã dịch từ Placeholder
                List<String> savedCommands = plugin.getDataConfig().getStringList("queue." + targetName.toLowerCase());
                savedCommands.add(targetCommand);
                plugin.getDataConfig().set("queue." + targetName.toLowerCase(), savedCommands);
                plugin.saveDataConfig();

                String offlineMsg = plugin.getMessageConfig().getString("player-offline").replace("%player%", targetName);
                sender.sendMessage(prefix + ColorUtils.colorize(offlineMsg));
            }
            return true;
        }

        sender.sendMessage(prefix + ColorUtils.colorize(plugin.getMessageConfig().getString("unknown-subcommand")));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (!sender.hasPermission("roycommanddelay.admin")) return completions;

        if (args.length == 1) {
            List<String> subCommands = Arrays.asList("reload", "info", "command");
            for (String sub : subCommands) {
                if (sub.toLowerCase().startsWith(args[0].toLowerCase())) completions.add(sub);
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("command")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(args[1].toLowerCase())) completions.add(p.getName());
            }
        }
        return completions;
    }
}