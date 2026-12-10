package me.funnyclans.glow.color;

import org.bukkit.Color;

import java.lang.reflect.Field;

public class ColorManager {

    public ColorManager() {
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

        return switch (colorName.toUpperCase()) {
            case "RED" -> "Красный";
            case "BLUE" -> "Синий";
            case "GREEN" -> "Зеленый";
            case "YELLOW" -> "Желтый";
            case "WHITE" -> "Белый";
            case "BLACK" -> "Черный";
            case "GRAY" -> "Серый";
            case "SILVER" -> "Серебряный";
            case "FUCHSIA" -> "Розовый";
            case "AQUA" -> "Аква";
            case "MAROON" -> "Бордовый";
            case "OLIVE" -> "Оливковый";
            case "LIME" -> "Лаймовый";
            case "TEAL" -> "Бирюзовый";
            case "NAVY" -> "Темно-синий";
            case "PURPLE" -> "Фиолетовый";
            case "ORANGE" -> "Оранжевый";
            default -> colorName;
        };
    }
}