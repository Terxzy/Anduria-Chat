package me.anduria.chat.chat;

import me.anduria.chat.AnduriaChat;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Holds the current chat format settings loaded from {@code chat/format.yml}.
 * Call {@link #reload()} after the config has been reloaded to pick up changes.
 */
public class ChatFormatManager {

    private static final String DEFAULT_FORMAT = "%prefix%%player%%suffix%&f: &7%message%";

    private final AnduriaChat plugin;

    private boolean enabled;
    private String format;

    public ChatFormatManager(AnduriaChat plugin) {
        this.plugin = plugin;
        reload();
    }

    /**
     * Reads the format and enabled flag from the configuration.
     * Should be called after {@link me.anduria.chat.config.ConfigManager#loadAll()}.
     */
    public void reload() {
        FileConfiguration config = plugin.getConfigManager().getConfig("format");

        if (config == null) {
            plugin.getLogger().warning("[ChatFormatManager] format.yml not loaded — using default format.");
            enabled = true;
            format  = DEFAULT_FORMAT;
            return;
        }

        enabled = config.getBoolean("chat.enabled", true);
        format  = config.getString("chat.format", DEFAULT_FORMAT);
    }

    // -------------------------------------------------------------------------

    /** Whether the custom chat format is active. */
    public boolean isEnabled() {
        return enabled;
    }

    /** The raw format template string (may contain %placeholders% and color codes). */
    public String getFormat() {
        return format;
    }
}
