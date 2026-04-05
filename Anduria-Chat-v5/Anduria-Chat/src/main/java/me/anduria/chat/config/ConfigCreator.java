package me.anduria.chat.config;

import me.anduria.chat.AnduriaChat;

import java.io.File;
import java.util.List;

/**
 * Creates the default directory structure and config files
 * the first time the plugin is enabled.
 */
public class ConfigCreator {

    private static final List<String> FOLDERS = List.of(
            "",               // root plugin folder
            "chat",
            "announcements",
            "commands",
            "badwords",
            "chatgames"
    );

    private static final List<String> RESOURCES = List.of(
            "config.yml",
            "chat/format.yml",
            "chat/messages.yml",
            "announcements/announcements.yml",
            "announcements/sounds.yml",
            "commands/commands.yml",
            "commands/aliases.yml",
            // BadWords
            "badwords/badwords.yml",
            "badwords/messages.yml",
            // ChatGames
            "chatgames/settings.yml",
            "chatgames/messages.yml",
            "chatgames/math.yml",
            "chatgames/guess-word.yml",
            "chatgames/copy-text.yml",
            "chatgames/scrambled.yml",
            "chatgames/hidden-word.yml",
            "chatgames/rewards.yml"
    );

    private final AnduriaChat plugin;

    public ConfigCreator(AnduriaChat plugin) {
        this.plugin = plugin;
    }

    /**
     * Creates all required folders and copies default config files from the JAR
     * if they do not already exist on disk.
     */
    public void createDefaults() {
        createFolders();
        saveResources();
    }

    // -------------------------------------------------------------------------

    private void createFolders() {
        for (String path : FOLDERS) {
            File folder = path.isEmpty()
                    ? plugin.getDataFolder()
                    : new File(plugin.getDataFolder(), path);

            if (!folder.exists() && folder.mkdirs()) {
                plugin.getLogger().info("[ConfigCreator] Created folder: " + folder.getPath());
            }
        }
    }

    private void saveResources() {
        for (String resource : RESOURCES) {
            File file = new File(plugin.getDataFolder(), resource);
            if (!file.exists()) {
                try {
                    plugin.saveResource(resource, false);
                    plugin.getLogger().info("[ConfigCreator] Created default: " + resource);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().severe("[ConfigCreator] Missing JAR resource: " + resource);
                }
            }
        }
    }
}
