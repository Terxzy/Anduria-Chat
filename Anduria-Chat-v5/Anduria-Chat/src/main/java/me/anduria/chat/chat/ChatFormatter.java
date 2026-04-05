package me.anduria.chat.chat;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.utils.ColorUtil;
import me.anduria.chat.utils.PlaceholderUtil;
import org.bukkit.entity.Player;

/**
 * Applies the configured format template to a chat message.
 *
 * Placeholder resolution order:
 *   1. Basic placeholders: %player%, %message%, %world%
 *   2. PlaceholderAPI extensions
 *   3. Vault prefix / suffix / rank
 *   4. Color codes (&x, #RGB, &#RGB)
 */
public class ChatFormatter {

    private final AnduriaChat plugin;

    public ChatFormatter(AnduriaChat plugin) {
        this.plugin = plugin;
    }

    /**
     * Formats the given chat message for the player using the configured format.
     *
     * @param player   the player who sent the message
     * @param message  the raw plain-text message
     * @param template the format template from format.yml
     * @return fully formatted string ready for Legacy deserialization (with § codes)
     */
    public String format(Player player, String message, String template) {
        // Step 1 — inject basic placeholders
        String result = template
                .replace("%player%",  player.getName())
                .replace("%message%", sanitizeMessage(message))
                .replace("%world%",   player.getWorld().getName());

        // Step 2 & 3 — PlaceholderAPI + Vault
        result = PlaceholderUtil.applyPlaceholders(player, result, plugin);

        // Step 4 — colorize
        return ColorUtil.colorize(result);
    }

    // -------------------------------------------------------------------------

    /**
     * Strips any § codes from the raw player input to prevent players from
     * injecting server-side color codes through their messages.
     */
    private String sanitizeMessage(String message) {
        if (message == null) return "";
        // Remove § (section sign) injections; & codes from players are left as-is
        // because they appear as plain & in the message component.
        return message.replace("§", "");
    }
}
