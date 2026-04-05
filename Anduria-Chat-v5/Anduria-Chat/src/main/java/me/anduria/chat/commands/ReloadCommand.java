package me.anduria.chat.commands;

import me.anduria.chat.AnduriaChat;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles the {@code /anduriachat reload} (alias {@code /ac reload}) command.
 *
 * <p>This is the <strong>only</strong> hardcoded command in the plugin.
 * Everything else is config-driven.</p>
 *
 * <p>Permission: {@code anduria.chat.reload}</p>
 */
public class ReloadCommand implements CommandExecutor, TabCompleter {

    private static final String PERMISSION   = "anduria.chat.reload";
    private static final String SUBCOMMAND   = "reload";

    private final AnduriaChat plugin;

    public ReloadCommand(AnduriaChat plugin) {
        this.plugin = plugin;
    }

    // -------------------------------------------------------------------------

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Permission check
        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(plugin.getMessageManager().getComponent("no-permission"));
            return true;
        }

        // Usage check
        if (args.length == 0 || !args[0].equalsIgnoreCase(SUBCOMMAND)) {
            sender.sendMessage(plugin.getMessageManager().getComponent("unknown-command"));
            return true;
        }

        // Execute reload
        plugin.reload();
        sender.sendMessage(plugin.getMessageManager().getComponent("reload"));
        return true;
    }

    // -------------------------------------------------------------------------

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERMISSION)) return List.of();

        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            if (SUBCOMMAND.startsWith(args[0].toLowerCase())) {
                completions.add(SUBCOMMAND);
            }
            return completions;
        }

        return List.of();
    }
}
