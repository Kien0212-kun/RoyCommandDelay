package com.orenai.roycommanddelay;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.entity.Player;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorUtils {
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    public static String colorize(String message) {
        if (message == null) return "";

        // Hỗ trợ Hex Color dạng &#ffffff
        Matcher matcher = HEX_PATTERN.matcher(message);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String color = matcher.group(1);
            matcher.appendReplacement(buffer, ChatColor.of("#" + color).toString());
        }
        matcher.appendTail(buffer);

        // Hỗ trợ mã màu cũ (&a, &b, &c...)
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }
}