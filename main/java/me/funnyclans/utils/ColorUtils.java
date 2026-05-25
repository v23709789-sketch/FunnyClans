package me.funnyclans.utils;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.Color;
import me.funnyclans.FunnyClans;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ColorUtils {

    private static final Pattern HEX_COLOR_PATTERN = Pattern.compile("&#([0-9a-fA-F]{6})");
    private static final Pattern HEX_COLOR_PATTERN_X = Pattern.compile("§x(§[0-9a-fA-F]){6}");

    public static FunnyClans plugin = FunnyClans.getInstance();

    private ColorUtils() {
    }

    public static String colorize(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        String processed = input;

        processed = processHexColors(processed);

        processed = ChatColor.translateAlternateColorCodes('&', processed);

        return processed;
    }

    private static String processHexColors(String input) {
        Matcher matcher = HEX_COLOR_PATTERN.matcher(input);
        StringBuffer buffer = new StringBuffer();

        while (matcher.find()) {
            try {
                String hex = matcher.group(1);
                StringBuilder hexFormat = new StringBuilder("§x");
                for (int i = 0; i < hex.length(); i++) {
                    hexFormat.append("§").append(hex.charAt(i));
                }
                matcher.appendReplacement(buffer, hexFormat.toString());
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid hex color code: " + matcher.group(1));
                matcher.appendReplacement(buffer, "§c[Invalid Hex Code]§r");
            }
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    public static List<String> colorize(List<String> lines) {
        List<String> coloredLines = new ArrayList<>();
        for (String line : lines) {
            coloredLines.add(colorize(line));
        }
        return coloredLines;
    }

    public static String stripColor(String input) {
        if (input == null) {
            return null;
        }
        return ChatColor.stripColor(input);
    }

    public static Color parseColor(String colorString) {
        if (colorString == null || colorString.isEmpty()) {
            return Color.WHITE;
        }

        colorString = colorString.trim().toUpperCase();

        switch (colorString) {
            case "RED": return Color.RED;
            case "BLUE": return Color.BLUE;
            case "GREEN": return Color.GREEN;
            case "YELLOW": return Color.YELLOW;
            case "PURPLE": return Color.PURPLE;
            case "ORANGE": return Color.ORANGE;
            case "WHITE": return Color.WHITE;
            case "BLACK": return Color.BLACK;
            case "FUCHSIA": return Color.FUCHSIA;
            case "AQUA": return Color.AQUA;
            case "GRAY": return Color.GRAY;
            case "SILVER": return Color.SILVER;
            case "MAROON": return Color.MAROON;
            case "OLIVE": return Color.OLIVE;
            case "LIME": return Color.LIME;
            case "TEAL": return Color.TEAL;
            case "NAVY": return Color.NAVY;
            case "NONE": return null;
        }

        if (colorString.startsWith("#")) {
            colorString = colorString.substring(1);
        }

        if (colorString.matches("[0-9A-F]{6}")) {
            try {
                int r = Integer.parseInt(colorString.substring(0, 2), 16);
                int g = Integer.parseInt(colorString.substring(2, 4), 16);
                int b = Integer.parseInt(colorString.substring(4, 6), 16);
                return Color.fromRGB(r, g, b);
            } catch (NumberFormatException e) {
                plugin.getLogger().warning("Invalid HEX color: " + colorString);
            }
        }

        return Color.WHITE;
    }

    public static ChatColor toChatColor(Color color) {
        if (color == null) {
            return ChatColor.WHITE;
        }
        return ChatColor.of(new java.awt.Color(color.asRGB()));
    }
}