package me.anduria.chat.commands;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * A dynamically registered command whose name, aliases, permission and
 * messages are all driven by {@code commands/commands.yml}.
 *
 * <p>Instances are created by {@link CustomCommandManager} and registered
 * at runtime through {@link CommandRegistrar}.</p>
 */
public class DynamicCommand extends Command {

    private final AnduriaChat   plugin;
    private final String        requiredPermission;
    private final List<String>  messages;

    /**
     * @param plugin             the plugin instance (for message lookups)
     * @param name               primary command name (first alias)
     * @param aliases            remaining aliases (may be empty)
     * @param requiredPermission permission node, or empty string for no restriction
     * @param messages           lines sent to the sender on execution
     */
    public DynamicCommand(AnduriaChat plugin,
                          String name,
                          List<String> aliases,
                          String requiredPermission,
                          List<String> messages) {
        super(name);
        this.plugin             = plugin;
        this.requiredPermission = requiredPermission != null ? requiredPermission : "";
        this.messages           = List.copyOf(messages);

        setAliases(aliases);
        setDescription("Custom command");

        if (!this.requiredPermission.isEmpty()) {
            setPermission(this.requiredPermission);
        }
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        // Permission check
        if (!requiredPermission.isEmpty() && !sender.hasPermission(requiredPermission)) {
            sender.sendMessage(plugin.getMessageManager().getComponent("no-permission"));
            return true;
        }

        // Send each configured line
        for (String line : messages) {
            Component component = LegacyComponentSerializer.legacySection()
                    .deserialize(ColorUtil.colorize(line));
            sender.sendMessage(component);
        }

        return true;
    }
}
