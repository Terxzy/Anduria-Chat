package me.anduria.chat.config;

import me.anduria.chat.AnduriaChat;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Central manager for all plugin configuration files.
 * Provides typed access by config key after calling {@link #loadAll()}.
 */
public class ConfigManager {

    // Internal key → file path mapping
    private static final Map<String, String> CONFIG_PATHS = new LinkedHashMap<>() {{
        // Core
        put("config",        "config.yml");
        put("format",        "chat/format.yml");
        put("messages",      "chat/messages.yml");
        put("announcements", "announcements/announcements.yml");
        put("sounds",        "announcements/sounds.yml");
        put("commands",      "commands/commands.yml");
        put("aliases",       "commands/aliases.yml");
        // BadWords
        put("badwords-config",   "badwords/badwords.yml");
        put("badwords-messages", "badwords/messages.yml");
        // ChatGames
        put("chatgame-settings",    "chatgames/settings.yml");
        put("chatgame-messages",    "chatgames/messages.yml");
        put("chatgame-math",        "chatgames/math.yml");
        put("chatgame-guess-word",  "chatgames/guess-word.yml");
        put("chatgame-copy-text",   "chatgames/copy-text.yml");
        put("chatgame-scrambled",   "chatgames/scrambled.yml");
        put("chatgame-hidden-word", "chatgames/hidden-word.yml");
        put("chatgame-rewards",     "chatgames/rewards.yml");
    }};

    private final AnduriaChat plugin;
    private final Map<String, FileConfiguration> loaded = new LinkedHashMap<>();
    private final Map<String, File> fileRefs = new LinkedHashMap<>();

    public ConfigManager(AnduriaChat plugin) {
        this.plugin = plugin;
    }

    /**
     * (Re)loads every known config file from disk.
     * Safe to call multiple times (e.g. on reload).
     */
    public void loadAll() {
        loaded.clear();
        fileRefs.clear();

        for (Map.Entry<String, String> entry : CONFIG_PATHS.entrySet()) {
            loadSingle(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Returns the loaded configuration for the given key,
     * or {@code null} if the file was not found / could not be loaded.
     */
    public FileConfiguration getConfig(String key) {
        return loaded.get(key);
    }

    /**
     * Returns the {@link File} reference for the given key.
     */
    public File getFile(String key) {
        return fileRefs.get(key);
    }

    // -------------------------------------------------------------------------

    private void loadSingle(String key, String relativePath) {
        File file = new File(plugin.getDataFolder(), relativePath);

        if (!file.exists()) {
            plugin.getLogger().warning("[ConfigManager] Missing config file: " + relativePath);
            return;
        }

        fileRefs.put(key, file);
        loaded.put(key, YamlConfiguration.loadConfiguration(file));
    }
}
