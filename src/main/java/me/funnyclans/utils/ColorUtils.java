package me.funnyclans.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ColorUtils {

    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final Pattern HEX_PATTERN_ALT = Pattern.compile("#([A-Fa-f0-9]{6})");

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('§')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    public static String colorize(String message) {
        if (message == null) return null;

        String processed = message;

        Matcher matcher = HEX_PATTERN.matcher(processed);
        StringBuilder buffer = new StringBuilder();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder replacement = new StringBuilder("§x");
            for (char c : hex.toCharArray()) {
                replacement.append('§').append(c);
            }
            matcher.appendReplacement(buffer, replacement.toString());
        }
        matcher.appendTail(buffer);
        processed = buffer.toString();

        matcher = HEX_PATTERN_ALT.matcher(processed);
        buffer = new StringBuilder();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder replacement = new StringBuilder("§x");
            for (char c : hex.toCharArray()) {
                replacement.append('§').append(c);
            }
            matcher.appendReplacement(buffer, replacement.toString());
        }
        matcher.appendTail(buffer);
        processed = buffer.toString();

        return processed.replace('&', '§');
    }

    public static Component toComponent(String message) {
        if (message == null || message.isEmpty()) {
            return Component.empty();
        }
        return SERIALIZER.deserialize(colorize(message)).decoration(TextDecoration.ITALIC, false);
    }

    public static String stripColor(String message) {
        if (message == null) return null;
        return message.replaceAll("&#[A-Fa-f0-9]{6}|#[A-Fa-f0-9]{6}|§x(§[A-Fa-f0-9]){6}|&[0-9a-fk-or]|§[0-9a-fk-or]", "");
    }

    public static List<String> colorize(List<String> messages) {
        if (messages == null) return null;
        return messages.stream()
                .map(ColorUtils::colorize)
                .collect(Collectors.toList());
    }
}