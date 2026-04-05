package me.anduria.chat.commands;

import me.anduria.chat.AnduriaChat;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads {@code commands/commands.yml} and registers each entry as a
 * {@link DynamicCommand} through the {@link CommandRegistrar}.
 *
 * <p>Call {@link #unregisterAll()} before re-calling {@link #loadAndRegister()}
 * to avoid duplicate command registrations on reload.</p>
 */
public class CustomCommandManager {

    private final AnduriaChat      plugin;
    private final CommandRegistrar registrar;

    public CustomCommandManager(AnduriaChat plugin) {
        this.plugin    = plugin;
        this.registrar = plugin.getCommandRegistrar();
    }

    /**
     * Parses commands.yml and registers all defined commands.
     * Should be called after configs have been (re)loaded.
     */
    public void loadAndRegister() {
        FileConfiguration config = plugin.getConfigManager().getConfig("commands");

        if (config == null) {
            plugin.getLogger().warning("[CustomCommandManager] commands.yml not loaded — skipping command registration.");
            return;
        }

        ConfigurationSection commandsSection = config.getConfigurationSection("commands");
        if (commandsSection == null) {
            plugin.getLogger().warning("[CustomCommandManager] 'commands' section missing in commands.yml.");
            return;
        }

        int count = 0;

        for (String key : commandsSection.getKeys(false)) {
            ConfigurationSection cmdSec = commandsSection.getConfigurationSection(key);
            if (cmdSec == null) continue;

            List<String> aliases    = cmdSec.getStringList("aliases");
            String       permission = cmdSec.getString("permission", "");
            List<String> messages   = cmdSec.getStringList("messages");

            if (aliases.isEmpty()) {
                plugin.getLogger().warning(
                        "[CustomCommandManager] Command '" + key + "' has no aliases — skipping.");
                continue;
            }

            // First alias is the primary command name; the rest become aliases
            String       primaryName   = aliases.get(0);
            List<String> otherAliases  = aliases.size() > 1
                    ? new ArrayList<>(aliases.subList(1, aliases.size()))
                    : new ArrayList<>();

            DynamicCommand command = new DynamicCommand(
                    plugin, primaryName, otherAliases, permission, messages);

            registrar.register(command);
            count++;
        }

        plugin.getLogger().info("[CustomCommandManager] Registered " + count + " custom command(s).");
    }

    /**
     * Delegates to {@link CommandRegistrar#unregisterAll()}.
     */
    public void unregisterAll() {
        registrar.unregisterAll();
    }
}
