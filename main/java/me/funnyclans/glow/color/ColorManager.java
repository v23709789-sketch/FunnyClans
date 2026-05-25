package me.funnyclans.glow.color;

import me.funnyclans.FunnyClans;
import org.bukkit.Color;

import java.lang.reflect.Field;

public class ColorManager {
    public final FunnyClans plugin;

    public ColorManager(FunnyClans plugin) {
        this.plugin = plugin;
    }

    public Color getBukkitColor(String colorName) {
        if (colorName == null || colorName.equalsIgnoreCase("NONE")) {
            return null;
        }

        try {
            Field field = Color.class.getDeclaredField(colorName.toUpperCase());
            field.setAccessible(true);
            return (Color) field.get(null);
        } catch (Exception e) {
            return Color.WHITE;
        }
    }

    public String getColorDisplayName(String colorName) {
        if (colorName == null || colorName.equalsIgnoreCase("NONE")) {
            return "Нет";
        }

        switch (colorName.toUpperCase()) {
            case "RED": return "Красный";
            case "BLUE": return "Синий";
            case "GREEN": return "Зеленый";
            case "YELLOW": return "Желтый";
            case "WHITE": return "Белый";
            case "BLACK": return "Черный";
            case "GRAY": return "Серый";
            case "SILVER": return "Серебряный";
            case "FUCHSIA": return "Розовый";
            case "AQUA": return "Аква";
            case "MAROON": return "Бордовый";
            case "OLIVE": return "Оливковый";
            case "LIME": return "Лаймовый";
            case "TEAL": return "Бирюзовый";
            case "NAVY": return "Темно-синий";
            case "PURPLE": return "Фиолетовый";
            case "ORANGE": return "Оранжевый";
            default: return colorName;
        }
    }

    public String getColorCode(String colorName) {
        switch (colorName.toUpperCase()) {
            case "RED": return "c";
            case "BLUE": return "9";
            case "GREEN": return "a";
            case "YELLOW": return "e";
            case "WHITE": return "f";
            case "BLACK": return "0";
            case "GRAY": return "7";
            case "SILVER": return "7";
            case "FUCHSIA": return "d";
            case "AQUA": return "b";
            case "MAROON": return "4";
            case "OLIVE": return "2";
            case "LIME": return "a";
            case "TEAL": return "3";
            case "NAVY": return "1";
            case "PURPLE": return "5";
            case "ORANGE": return "6";
            default: return "f";
        }
    }
}