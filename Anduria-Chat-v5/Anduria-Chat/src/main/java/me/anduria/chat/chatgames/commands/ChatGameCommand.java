package me.anduria.chat.chatgames.commands;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.chatgames.ChatGameManager;
import me.anduria.chat.chatgames.GameType;
import me.anduria.chat.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.Optional;

/**
 * Handles /chatgame (alias /cg).
 *
 * Subcommands:
 *   start <type>  — starts a specific game type
 *   stop          — stops the current game
 *
 * Permission: anduria.chat.chatgames.start
 */
public class ChatGameCommand implements CommandExecutor {

    private static final String PERM_START = "anduria.chat.chatgames.start";

    private final AnduriaChat     plugin;
    private final ChatGameManager manager;

    public ChatGameCommand(AnduriaChat plugin) {
        this.plugin  = plugin;
        this.manager = plugin.getChatGameManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERM_START)) {
            sendMsg(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            sendRaw(sender, "&7Použití: &f/" + label + " start <typ> &7nebo &f/" + label + " stop");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "start" -> handleStart(sender, label, args);
            case "stop"  -> handleStop(sender);
            default      -> sendRaw(sender, "&7Použití: &f/" + label + " start <typ> &7nebo &f/" + label + " stop");
        }
        return true;
    }

    // -------------------------------------------------------------------------

    private void handleStart(CommandSender sender, String label, String[] args) {
        if (args.length < 2) {
            sendMsg(sender, "invalid-game");
            return;
        }

        if (manager.hasActiveGame()) {
            sendMsg(sender, "already-running");
            return;
        }

        Optional<GameType> optType = GameType.fromKey(args[1].toLowerCase());
        if (optType.isEmpty()) {
            sendMsg(sender, "invalid-game");
            return;
        }

        GameType type = optType.get();
        manager.startGame(type);
        sendMsgWithReplacements(sender, "started", "%type%", type.getDisplayName());
    }

    private void handleStop(CommandSender sender) {
        if (!manager.hasActiveGame()) {
            sendMsg(sender, "no-game-running");
            return;
        }
        manager.stopCurrentGame();
        sendMsg(sender, "stopped");
    }

    // -------------------------------------------------------------------------
    // Message helpers — read from chatgames/messages.yml (multi-line aware)
    // -------------------------------------------------------------------------

    private void sendMsg(CommandSender sender, String key) {
        for (Component comp : resolveMsg(key)) {
            sender.sendMessage(comp);
        }
    }

    private void sendMsgWithReplacements(CommandSender sender, String key, String... pairs) {
        for (Component comp : resolveMsgWithReplacements(key, pairs)) {
            sender.sendMessage(comp);
        }
    }

    private void sendRaw(CommandSender sender, String raw) {
        sender.sendMessage(component(raw));
    }

    private List<Component> resolveMsg(String key) {
        return getMsgLines(key).stream()
                .map(l -> component(ColorUtil.colorize(l)))
                .toList();
    }

    private List<Component> resolveMsgWithReplacements(String key, String... pairs) {
        return getMsgLines(key).stream().map(line -> {
            for (int i = 0; i + 1 < pairs.length; i += 2) {
                line = line.replace(pairs[i], pairs[i + 1]);
            }
            return component(ColorUtil.colorize(line));
        }).toList();
    }

    private List<String> getMsgLines(String key) {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-messages");
        if (cfg == null) return List.of("&c[ChatGame] Config not loaded.");
        String path = "messages." + key;
        return cfg.isList(path) ? cfg.getStringList(path)
                : List.of(cfg.getString(path, "&c[ChatGame] Missing: " + key));
    }

    private Component component(String colorized) {
        return LegacyComponentSerializer.legacySection().deserialize(colorized);
    }
}
