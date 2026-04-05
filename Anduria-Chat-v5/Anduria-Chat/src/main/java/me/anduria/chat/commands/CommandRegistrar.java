package me.anduria.chat.commands;

import me.anduria.chat.AnduriaChat;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.SimpleCommandMap;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Handles runtime registration and un-registration of {@link DynamicCommand}s
 * by directly accessing Bukkit's internal {@link SimpleCommandMap}.
 *
 * <p>This approach is necessary because Bukkit's public API does not expose
 * a method for registering commands after the server has started.</p>
 */
public class CommandRegistrar {

    private final AnduriaChat plugin;

    private CommandMap            commandMap;
    private Map<String, Command>  knownCommands;

    /** Tracks every name/alias we have registered so we can clean them up later. */
    private final List<String> registeredNames = new ArrayList<>();

    public CommandRegistrar(AnduriaChat plugin) {
        this.plugin = plugin;
        initReflection();
    }

    // -------------------------------------------------------------------------
    // Public API

    /**
     * Registers a {@link DynamicCommand} into the server's command map.
     * The plugin prefix ({@code anduria-chat:name}) is also registered automatically.
     */
    public void register(DynamicCommand command) {
        if (commandMap == null) {
            plugin.getLogger().severe("[CommandRegistrar] CommandMap unavailable — cannot register: "
                    + command.getName());
            return;
        }

        String prefix = plugin.getName().toLowerCase().replace("-", "");
        commandMap.register(prefix, command);

        // Track primary name + all aliases for later removal
        track(command.getName().toLowerCase());
        track(prefix + ":" + command.getName().toLowerCase());
        for (String alias : command.getAliases()) {
            track(alias.toLowerCase());
            track(prefix + ":" + alias.toLowerCase());
        }
    }

    /**
     * Un-registers every command that was registered through this registrar
     * and clears the tracking list. Safe to call multiple times.
     */
    public void unregisterAll() {
        if (knownCommands == null) return;

        for (String name : registeredNames) {
            Command cmd = knownCommands.get(name);
            if (cmd != null) {
                cmd.unregister(commandMap);
            }
            knownCommands.remove(name);
        }

        registeredNames.clear();
        plugin.getLogger().info("[CommandRegistrar] All dynamic commands unregistered.");
    }

    // -------------------------------------------------------------------------
    // Internals

    @SuppressWarnings("unchecked")
    private void initReflection() {
        try {
            // Access the server's CommandMap field
            Field mapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            mapField.setAccessible(true);
            commandMap = (CommandMap) mapField.get(Bukkit.getServer());

            // Access the internal knownCommands map inside SimpleCommandMap
            Field knownField = SimpleCommandMap.class.getDeclaredField("knownCommands");
            knownField.setAccessible(true);
            knownCommands = (Map<String, Command>) knownField.get(commandMap);

        } catch (NoSuchFieldException | IllegalAccessException e) {
            plugin.getLogger().severe(
                    "[CommandRegistrar] Reflection failed — dynamic commands will not work: "
                    + e.getMessage());
        }
    }

    private void track(String name) {
        if (!registeredNames.contains(name)) {
            registeredNames.add(name);
        }
    }
}
