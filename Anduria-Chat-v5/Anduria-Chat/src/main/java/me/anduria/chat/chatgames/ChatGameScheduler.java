package me.anduria.chat.chatgames;

import me.anduria.chat.AnduriaChat;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Manages the optional auto-repeat behaviour of the ChatGames system.
 *
 * <p>When {@code auto-repeat: true} in settings.yml, after each game ends
 * (win or timeout) this scheduler waits for the configured interval and
 * then starts a random enabled game type automatically.</p>
 *
 * <p>When {@code auto-repeat: false} (default), games only start via
 * {@code /chatgame start <type>} — this scheduler does nothing.</p>
 */
public class ChatGameScheduler {

    private final AnduriaChat      plugin;
    private final ChatGameManager  manager;
    private BukkitTask             pendingTask;

    public ChatGameScheduler(AnduriaChat plugin, ChatGameManager manager) {
        this.plugin  = plugin;
        this.manager = manager;
    }

    /**
     * If auto-repeat is enabled, schedules the next game after the configured interval.
     *
     * @param preferredType the type to start next, or {@code null} for a random enabled type
     */
    public void scheduleNext(GameType preferredType) {
        cancel(); // prevent duplicate tasks

        if (!isAutoRepeatEnabled()) return;

        int intervalSeconds = getInterval();

        pendingTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (manager.hasActiveGame()) return; // a game was started manually in the meantime

            GameType type = (preferredType != null) ? preferredType : pickRandomEnabledType();
            if (type == null) {
                plugin.getLogger().warning("[ChatGameScheduler] No enabled game types found for auto-repeat.");
                return;
            }

            manager.startGame(type);
        }, intervalSeconds * 20L);
    }

    /**
     * Cancels any pending auto-repeat task. Safe to call multiple times.
     */
    public void cancel() {
        if (pendingTask != null && !pendingTask.isCancelled()) {
            pendingTask.cancel();
        }
        pendingTask = null;
    }

    // -------------------------------------------------------------------------

    private boolean isAutoRepeatEnabled() {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-settings");
        return cfg != null && cfg.getBoolean("chatgames.auto-repeat", false);
    }

    private int getInterval() {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-settings");
        return cfg != null ? cfg.getInt("chatgames.interval", 300) : 300;
    }

    private GameType pickRandomEnabledType() {
        List<GameType> enabled = new ArrayList<>();

        for (GameType type : GameType.values()) {
            if (isTypeEnabled(type)) enabled.add(type);
        }

        if (enabled.isEmpty()) return null;
        return enabled.get(ThreadLocalRandom.current().nextInt(enabled.size()));
    }

    private boolean isTypeEnabled(GameType type) {
        String cfgKey = "chatgame-" + type.getConfigKey();
        FileConfiguration cfg = plugin.getConfigManager().getConfig(cfgKey);
        if (cfg == null) return false;
        return cfg.getBoolean(type.getConfigKey() + ".enabled", true);
    }
}
