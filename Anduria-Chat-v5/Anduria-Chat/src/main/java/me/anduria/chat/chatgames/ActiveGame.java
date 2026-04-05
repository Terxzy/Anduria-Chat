package me.anduria.chat.chatgames;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Abstract base for every chat game type.
 *
 * Multi-line support: {@link #getMsgLines(String)} reads a List<String> from
 * chatgames/messages.yml and {@link #broadcastLines(List, String...)} broadcasts
 * each line with placeholder replacements applied.
 *
 * Thread-safety: {@link #tryClaimWin()} uses AtomicBoolean so only one player wins
 * even when answers arrive on the async chat thread simultaneously.
 */
public abstract class ActiveGame {

    protected final AnduriaChat plugin;
    protected final GameType    gameType;

    /** Set by subclass inside {@link #start(Runnable)}. */
    protected String correctAnswer;

    private final AtomicBoolean winClaimed = new AtomicBoolean(false);
    private BukkitTask timeoutTask;

    // =========================================================================

    protected ActiveGame(AnduriaChat plugin, GameType gameType) {
        this.plugin   = plugin;
        this.gameType = gameType;
    }

    // =========================================================================
    // Abstract API
    // =========================================================================

    public abstract void start(Runnable onTimeout);
    public abstract boolean checkAnswer(String input);

    // =========================================================================
    // Shared helpers
    // =========================================================================

    /** Atomically marks this game as won. Returns true only for the FIRST caller. */
    public boolean tryClaimWin() {
        return winClaimed.compareAndSet(false, true);
    }

    public void cancelTimeout() {
        if (timeoutTask != null && !timeoutTask.isCancelled()) {
            timeoutTask.cancel();
        }
        timeoutTask = null;
    }

    public GameType getType()          { return gameType; }
    public String   getCorrectAnswer() { return correctAnswer; }

    // =========================================================================
    // Protected utilities
    // =========================================================================

    /**
     * Reads a message key from chatgames/messages.yml as a List<String>.
     * Falls back gracefully to a single-item list on missing config or key.
     */
    protected List<String> getMsgLines(String key) {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-messages");
        if (cfg == null) return List.of("&c[ChatGame] Config not loaded.");

        String path = "messages." + key;

        if (cfg.isList(path)) {
            List<String> lines = cfg.getStringList(path);
            return lines.isEmpty() ? List.of("&c[ChatGame] Empty message: " + key) : lines;
        }

        // Fallback: single string (backwards-compat)
        String single = cfg.getString(path, "&c[ChatGame] Missing: " + key);
        return List.of(single);
    }

    /**
     * Broadcasts a list of message lines to all online players.
     * Each occurrence of placeholder pairs (alternating key/value) is replaced before
     * color processing.
     *
     * @param lines        raw lines from config (may contain color codes)
     * @param replacements alternating placeholder/value pairs: "%key%", "value", ...
     */
    protected void broadcastLines(List<String> lines, String... replacements) {
        for (String raw : lines) {
            String processed = applyReplacements(raw, replacements);
            Component comp = LegacyComponentSerializer.legacySection()
                    .deserialize(ColorUtil.colorize(processed));
            sendToAll(comp);
        }
    }

    protected void scheduleTimeout(Runnable onTimeout) {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-settings");
        int seconds = cfg != null ? cfg.getInt("chatgames.timeout", 60) : 60;
        timeoutTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!winClaimed.get()) onTimeout.run();
        }, seconds * 20L);
    }

    // =========================================================================
    // Private helpers
    // =========================================================================

    private String applyReplacements(String text, String... pairs) {
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            text = text.replace(pairs[i], pairs[i + 1]);
        }
        return text;
    }

    private void sendToAll(Component comp) {
        for (Player p : Bukkit.getOnlinePlayers()) p.sendMessage(comp);
    }
}
