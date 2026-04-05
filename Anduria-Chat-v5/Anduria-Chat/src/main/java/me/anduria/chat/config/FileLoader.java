package me.anduria.chat.config;

import me.anduria.chat.AnduriaChat;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

/**
 * Low-level helper for loading individual YAML files.
 * Used by other managers that need to read a specific file on demand.
 */
public class FileLoader {

    private final AnduriaChat plugin;

    public FileLoader(AnduriaChat plugin) {
        this.plugin = plugin;
    }

    /**
     * Loads a YAML file relative to the plugin data folder.
     *
     * @param relativePath path relative to {@code plugins/Anduria-Chat/}
     * @return loaded configuration (empty if file not found)
     */
    public FileConfiguration load(String relativePath) {
        File file = new File(plugin.getDataFolder(), relativePath);

        if (!file.exists()) {
            plugin.getLogger().warning("[FileLoader] File not found: " + relativePath);
            return new YamlConfiguration();
        }

        return YamlConfiguration.loadConfiguration(file);
    }

    /**
     * Copies a resource from the plugin JAR to the data folder if it does not exist yet.
     */
    public void saveDefault(String resourcePath) {
        File target = new File(plugin.getDataFolder(), resourcePath);
        if (!target.exists()) {
            try {
                plugin.saveResource(resourcePath, false);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("[FileLoader] Resource not found in JAR: " + resourcePath);
            }
        }
    }
}
