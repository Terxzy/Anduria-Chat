package me.anduria.chat.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.md_5.bungee.api.ChatColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles all color code conversions including legacy (&x) and hex (#RRGGBB / &#RRGGBB).
 */
public final class ColorUtil {

    // Matches &#RRGGBB
    private static final Pattern PATTERN_AMP_HASH = Pattern.compile("&#([A-Fa-f0-9]{6})");
    // Matches #RRGGBB (standalone, not preceded by &)
    private static final Pattern PATTERN_HASH = Pattern.compile("(?<!&)#([A-Fa-f0-9]{6})");

    private ColorUtil() {}

    /**
     * Converts a string with &x codes, #RRGGBB and &#RRGGBB into a string
     * with § (section sign) color codes understood by BungeeCord's legacy API.
     *
     * @param text raw text with color codes
     * @return colorized string with § codes
     */
    public static String colorize(String text) {
        if (text == null || text.isEmpty()) return text == null ? "" : text;

        // Step 1: Convert &#RRGGBB → §x§R§R§G§G§B§B
        text = convertHexPattern(text, PATTERN_AMP_HASH);

        // Step 2: Convert #RRGGBB → §x§R§R§G§G§B§B
        text = convertHexPattern(text, PATTERN_HASH);

        // Step 3: Translate legacy &x codes → §x codes
        text = ChatColor.translateAlternateColorCodes('&', text);

        return text;
    }

    /**
     * Colorizes a string and returns it as an Adventure Component.
     */
    public static Component colorizeComponent(String text) {
        return LegacyComponentSerializer.legacySection().deserialize(colorize(text));
    }

    /**
     * Colorizes a list of lines and sends each as a Component to a sender.
     */
    public static Component[] colorizeComponents(java.util.List<String> lines) {
        return lines.stream()
                .map(ColorUtil::colorizeComponent)
                .toArray(Component[]::new);
    }

    // -------------------------------------------------------------------------

    private static String convertHexPattern(String text, Pattern pattern) {
        Matcher matcher = pattern.matcher(text);
        StringBuilder sb = new StringBuilder();

        while (matcher.find()) {
            String hex = matcher.group(1);
            // Build §x§R§R§G§G§B§B replacement
            StringBuilder replacement = new StringBuilder("§x");
            for (char c : hex.toCharArray()) {
                replacement.append('§').append(c);
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement.toString()));
        }

        matcher.appendTail(sb);
        return sb.toString();
    }
}
