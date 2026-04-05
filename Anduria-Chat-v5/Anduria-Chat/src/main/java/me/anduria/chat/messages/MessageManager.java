package me.anduria.chat.messages;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Manages all plugin-facing messages loaded from {@code chat/messages.yml}.
 * Every message is colorized automatically before delivery.
 */
public class MessageManager {

    private final AnduriaChat plugin;
    private FileConfiguration config;

    public MessageManager(AnduriaChat plugin) {
        this.plugin = plugin;
        reload();
    }

    /**
     * Reloads messages from the (already reloaded) ConfigManager.
     */
    public void reload() {
        config = plugin.getConfigManager().getConfig("messages");
    }

    // -------------------------------------------------------------------------
    // Retrieval

    /**
     * Returns the raw (§-colorized) string for the given message key.
     * Falls back to a warning string if the key is missing.
     *
     * @param key the message key under {@code messages:} in messages.yml
     */
    public String getRaw(String key) {
        if (config == null) return fallback(key);
        String value = config.getString("messages." + key);
        if (value == null) return fallback(key);
        return ColorUtil.colorize(value);
    }

    /**
     * Returns the message as an Adventure {@link Component}.
     */
    public Component getComponent(String key) {
        return ColorUtil.colorizeComponent(getRaw(key));
    }

    // -------------------------------------------------------------------------
    // Sending helpers

    /**
     * Sends the message identified by {@code key} to the given sender.
     */
    public void send(CommandSender sender, String key) {
        sender.sendMessage(getComponent(key));
    }

    /**
     * Sends the message with simple text replacements applied.
     * Provide pairs: placeholder, replacement.
     *
     * <pre>messageManager.send(player, "some-key", "%player%", player.getName());</pre>
     */
    public void send(CommandSender sender, String key, String... pairs) {
        String raw = getRaw(key);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            raw = raw.replace(pairs[i], pairs[i + 1]);
        }
        sender.sendMessage(ColorUtil.colorizeComponent(raw));
    }

    // -------------------------------------------------------------------------

    private String fallback(String key) {
        plugin.getLogger().warning("[MessageManager] Missing message key: messages." + key);
        return ColorUtil.colorize("&c[Anduria-Chat] Missing message: " + key);
    }
}
