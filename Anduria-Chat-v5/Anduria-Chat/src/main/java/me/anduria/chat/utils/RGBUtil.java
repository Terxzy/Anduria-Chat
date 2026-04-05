package me.anduria.chat.utils;

import net.md_5.bungee.api.ChatColor;

import java.awt.*;
import java.util.regex.Pattern;

/**
 * Utility class for RGB / hex color operations.
 */
public final class RGBUtil {

    private static final Pattern HEX_PATTERN = Pattern.compile("^[A-Fa-f0-9]{6}$");

    private RGBUtil() {}

    /**
     * Converts a hex string (with or without leading #) to a BungeeCord ChatColor.
     *
     * @param hex the hex string, e.g. "#FF5733" or "FF5733"
     * @return the matching ChatColor, or WHITE if parsing fails
     */
    public static ChatColor fromHex(String hex) {
        if (hex == null) return ChatColor.WHITE;
        hex = hex.replace("#", "").replace("&", "").trim();
        if (!isValidHex(hex)) return ChatColor.WHITE;

        try {
            Color color = Color.decode("#" + hex);
            return ChatColor.of(color);
        } catch (NumberFormatException e) {
            return ChatColor.WHITE;
        }
    }

    /**
     * Returns true if the given string (without #) is a valid 6-digit hex code.
     */
    public static boolean isValidHex(String hex) {
        if (hex == null) return false;
        String clean = hex.replace("#", "").replace("&", "").trim();
        return HEX_PATTERN.matcher(clean).matches();
    }

    /**
     * Converts a Color to its hex string representation, e.g. "#FF5733".
     */
    public static String toHexString(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }
}
