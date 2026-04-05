package me.anduria.chat.chatgames.commands;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.chatgames.GameType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public class ChatGameTabCompleter implements TabCompleter {

    private static final String PERM_START = "anduria.chat.chatgames.start";
    private final AnduriaChat plugin;

    public ChatGameTabCompleter(AnduriaChat plugin) { this.plugin = plugin; }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String label, String[] args) {
        if (!sender.hasPermission(PERM_START)) return List.of();

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            for (String sub : List.of("start", "stop")) {
                if (sub.startsWith(args[0].toLowerCase())) completions.add(sub);
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("start")) {
            for (GameType type : GameType.values()) {
                if (isEnabled(type) && type.getConfigKey().startsWith(args[1].toLowerCase())) {
                    completions.add(type.getConfigKey());
                }
            }
        }

        return completions;
    }

    private boolean isEnabled(GameType type) {
        String key = "chatgame-" + type.getConfigKey();
        FileConfiguration cfg = plugin.getConfigManager().getConfig(key);
        return cfg != null && cfg.getBoolean(type.getConfigKey() + ".enabled", true);
    }
}
