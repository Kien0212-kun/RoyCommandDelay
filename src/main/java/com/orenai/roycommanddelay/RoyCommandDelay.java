package com.orenai.roycommanddelay;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RoyCommandDelay extends JavaPlugin {

    private File messageFile, dataFile, schedulerFile;
    private FileConfiguration messageConfig, dataConfig, schedulerConfig;
    private boolean papiEnabled = false;

    // Bộ nhớ đệm lưu các tác vụ đã chạy trong giây hiện tại để tránh trigger lặp lại
    private final Set<String> executedTasks = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        createMessageConfig();
        createDataConfig();
        createSchedulerConfig();

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            papiEnabled = true;
            getLogger().info("Đã tìm thấy và tích hợp thành công PlaceholderAPI!");
        }

        getCommand("rcd").setExecutor(new RCDCommand(this));
        getCommand("rcd").setTabCompleter(new RCDCommand(this));
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);

        // Khởi động bộ quét thời gian đa định dạng
        startSchedulerChecker();

        getLogger().info("RoyCommandDelay đã được kích hoạt thành công! Tác giả: OreNaiDauCac");
    }

    @Override
    public void onDisable() {
        saveDataConfig();
        getLogger().info("RoyCommandDelay đã bị vô hiệu hóa!");
    }

    private void createSchedulerConfig() {
        schedulerFile = new File(getDataFolder(), "schedulers.yml");
        if (!schedulerFile.exists()) {
            schedulerFile.getParentFile().mkdirs();
            saveResource("schedulers.yml", false);
        }
        schedulerConfig = YamlConfiguration.loadConfiguration(schedulerFile);
    }

    public FileConfiguration getSchedulerConfig() {
        return schedulerConfig;
    }

    // Hệ thống quét và xử lý thông minh 3 định dạng thời gian
    private void startSchedulerChecker() {
        // Khởi tạo các bộ định dạng sẵn
        DateTimeFormatter fullFormatter = DateTimeFormatter.ofPattern("HH:mm:ss - dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        new BukkitRunnable() {
            @Override
            public void run() {
                LocalDateTime now = LocalDateTime.now();

                // Đổi thời gian thực tại giây này thành 3 chuỗi định dạng khác nhau
                String currentFullStr = now.format(fullFormatter);
                String currentTimeStr = now.format(timeFormatter);
                String currentScaleStr = now.format(dateFormatter);

                // Điều kiện kiểm tra xem có phải đúng 00:00:00 (Nửa đêm) hay không
                boolean isMidnight = now.getHour() == 0 && now.getMinute() == 0 && now.getSecond() == 0;

                if (schedulerConfig.getConfigurationSection("schedulers") == null) return;

                for (String id : schedulerConfig.getConfigurationSection("schedulers").getKeys(false)) {
                    List<String> configuredTimes = schedulerConfig.getStringList("schedulers." + id + ".time");

                    boolean matchFound = false;

                    for (String timeConfig : configuredTimes) {
                        timeConfig = timeConfig.trim();

                        // TH1: Khớp định dạng đầy đủ (Ví dụ: "05:01:20 - 24/05/2026")
                        if (timeConfig.equals(currentFullStr)) {
                            matchFound = true;
                            break;
                        }

                        // TH2: Khớp định dạng lặp lại hàng ngày (Ví dụ: "12:00:00")
                        if (timeConfig.equals(currentTimeStr)) {
                            matchFound = true;
                            break;
                        }

                        // TH3: Khớp định dạng chạy ngày cố định lúc 0h (Ví dụ: "01/06/2026")
                        if (timeConfig.equals(currentScaleStr) && isMidnight) {
                            matchFound = true;
                            break;
                        }
                    }

                    // Nếu tìm thấy bất kỳ định dạng nào khớp
                    if (matchFound) {
                        // Tạo key định danh duy nhất dựa trên ID và Giây hiện tại để không bị trùng lặp
                        String uniqueKey = id + "@" + currentFullStr;

                        if (!executedTasks.contains(uniqueKey)) {
                            executedTasks.add(uniqueKey);
                            executeScheduledCommands(id);
                        }
                    }
                }
            }
        }.runTaskTimer(this, 0L, 20L); // Chạy quét 1 giây 1 lần
    }

    private void executeScheduledCommands(String id) {
        List<String> commands = schedulerConfig.getStringList("schedulers." + id + ".commands");
        if (commands.isEmpty()) return;

        long delayTicks = schedulerConfig.getLong("settings.delay", 0L);

        if (delayTicks <= 0) {
            for (String cmd : commands) {
                dispatchConsoleCommand(cmd);
            }
        } else {
            new BukkitRunnable() {
                int index = 0;

                @Override
                public void run() {
                    if (index >= commands.size()) {
                        this.cancel();
                        return;
                    }

                    String cmd = commands.get(index);
                    dispatchConsoleCommand(cmd);
                    index++;
                }
            }.runTaskTimer(this, 0L, delayTicks);
        }
    }

    private void dispatchConsoleCommand(String command) {
        String finalCmd = command;
        if (papiEnabled) {
            finalCmd = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(null, finalCmd);
        }
        getServer().dispatchCommand(getServer().getConsoleSender(), finalCmd);
    }

    // Các hàm quản lý file cấu hình khác giữ nguyên
    private void createMessageConfig() {
        messageFile = new File(getDataFolder(), "message.yml");
        if (!messageFile.exists()) {
            messageFile.getParentFile().mkdirs();
            saveResource("message.yml", false);
        }
        messageConfig = YamlConfiguration.loadConfiguration(messageFile);
    }

    public FileConfiguration getMessageConfig() {
        return messageConfig;
    }

    private void createDataConfig() {
        dataFile = new File(getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    public FileConfiguration getDataConfig() {
        return dataConfig;
    }

    public void saveDataConfig() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void reloadPluginConfigs() {
        reloadConfig();
        messageConfig = YamlConfiguration.loadConfiguration(messageFile);
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        schedulerConfig = YamlConfiguration.loadConfiguration(schedulerFile);
        executedTasks.clear();
    }

    public boolean isPapiEnabled() {
        return papiEnabled;
    }
}