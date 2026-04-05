package me.anduria.chat.badwords;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.utils.ColorUtil;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collections;
import java.util.List;

/**
 * Loads and holds the active {@link BadWordData} from {@code badwords/badwords.yml}.
 * Provides message-retrieval helpers for the BadWords system.
 */
public class BadWordManager {

    private final AnduriaChat plugin;
    private BadWordData data;
    private FileConfiguration messagesConfig;

    public BadWordManager(AnduriaChat plugin) {
        this.plugin = plugin;
        reload();
    }

    /**
     * (Re)loads config and messages from the ConfigManager.
     */
    public void reload() {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("badwords-config");
        messagesConfig         = plugin.getConfigManager().getConfig("badwords-messages");

        if (cfg == null) {
            plugin.getLogger().warning("[BadWordManager] badwords.yml not loaded.");
            data = new BadWordData(false, BadWordData.MatchMode.CONTAINS,
                    List.of(), List.of());
            return;
        }

        boolean     enabled   = cfg.getBoolean("badwords.enabled", false);
        String      modeStr   = cfg.getString("badwords.mode", "CONTAINS");
        List<String> blocked  = Collections.unmodifiableList(cfg.getStringList("badwords.blocked"));
        List<String> wl       = Collections.unmodifiableList(cfg.getStringList("badwords.whitelist"));

        data = new BadWordData(enabled, BadWordData.MatchMode.fromString(modeStr), blocked, wl);
    }

    // -------------------------------------------------------------------------

    public BadWordData getData() {
        return data;
    }

    /** Returns the colorized message for the given key from badwords/messages.yml. */
    public String getMessage(String key) {
        if (messagesConfig == null) return ColorUtil.colorize("&c[Anduria-Chat] Missing badwords message: " + key);
        String raw = messagesConfig.getString("messages." + key,
                "&c[Anduria-Chat] Missing message: " + key);
        return ColorUtil.colorize(raw);
    }
}
