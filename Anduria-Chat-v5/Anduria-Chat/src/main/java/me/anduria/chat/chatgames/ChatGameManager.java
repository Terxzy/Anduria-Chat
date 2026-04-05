package me.anduria.chat.chatgames;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.chatgames.games.*;
import me.anduria.chat.chatgames.rewards.RewardData;
import me.anduria.chat.chatgames.rewards.RewardExecutor;
import me.anduria.chat.chatgames.rewards.RewardManager;
import me.anduria.chat.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;

/**
 * Central orchestrator for the ChatGames system.
 * All state-modifying methods must be called on the MAIN server thread.
 */
public class ChatGameManager {

    private final AnduriaChat       plugin;
    private final RewardManager     rewardManager;
    private final RewardExecutor    rewardExecutor;
    private final ChatGameScheduler scheduler;

    private volatile ActiveGame currentGame;

    public ChatGameManager(AnduriaChat plugin) {
        this.plugin        = plugin;
        this.rewardManager = new RewardManager(plugin);
        this.rewardExecutor= new RewardExecutor(plugin);
        this.scheduler     = new ChatGameScheduler(plugin, this);
    }

    // =========================================================================
    // Public API
    // =========================================================================

    public boolean startGame(GameType type) {
        if (currentGame != null) return false;
        currentGame = createGame(type);
        currentGame.start(this::handleTimeout);
        plugin.getLogger().info("[ChatGameManager] Started: " + type.getDisplayName());
        return true;
    }

    /**
     * Forcefully stops the current game. Broadcasts the game-stopped message.
     * @return true if a game was running and was stopped, false if nothing was running.
     */
    public boolean stopCurrentGame() {
        if (currentGame == null) return false;
        currentGame.cancelTimeout();
        currentGame = null;
        scheduler.cancel();
        broadcastAll(getMsgLines("game-stopped"));
        return true;
    }

    /** Called from ChatGameListener (main thread) after tryClaimWin() succeeds. */
    public void processWin(Player player, ActiveGame claimedGame) {
        if (currentGame != claimedGame) return; // stale reference (reload happened)

        claimedGame.cancelTimeout();
        GameType type = claimedGame.getType();
        currentGame = null;

        broadcastAll(getMsgLines("winner"),
                "%player%", player.getName(),
                "%type%",   type.getDisplayName());

        Optional<RewardData> reward = rewardManager.pickReward();
        reward.ifPresent(r -> rewardExecutor.execute(player, r));

        scheduler.scheduleNext(null);
    }

    /** Called when the game timeout fires (main thread, via runTaskLater). */
    public void handleTimeout() {
        if (currentGame == null) return;
        String answer = currentGame.getCorrectAnswer();
        GameType type = currentGame.getType();
        currentGame = null;

        broadcastAll(getMsgLines("timeout"),
                "%answer%", answer,
                "%type%",   type.getDisplayName());

        scheduler.scheduleNext(null);
    }

    /** Stop active game and cancel scheduler. Called on reload and disable. */
    public void stopAll() {
        scheduler.cancel();
        if (currentGame != null) {
            currentGame.cancelTimeout();
            currentGame = null;
        }
    }

    public void reload() {
        stopAll();
        rewardManager.reload();
    }

    public boolean hasActiveGame()     { return currentGame != null; }
    public ActiveGame getCurrentGame() { return currentGame; }

    public boolean isHideAnswerEnabled() {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-settings");
        return cfg == null || cfg.getBoolean("chatgames.hide-answer", true);
    }

    public RewardManager getRewardManager() { return rewardManager; }

    // =========================================================================
    // Helpers
    // =========================================================================

    private ActiveGame createGame(GameType type) {
        return switch (type) {
            case MATH        -> new MathGame(plugin);
            case GUESS_WORD  -> new GuessWordGame(plugin);
            case COPY_TEXT   -> new CopyTextGame(plugin);
            case SCRAMBLED   -> new ScrambledWordGame(plugin);
            case HIDDEN_WORD -> new HiddenWordGame(plugin);
        };
    }

    /**
     * Reads a message key as List<String> (multi-line), with fallback for single-string.
     */
    private List<String> getMsgLines(String key, String... replacements) {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-messages");
        List<String> lines;
        if (cfg == null) {
            lines = List.of("&c[ChatGame] Config missing for key: " + key);
        } else {
            String path = "messages." + key;
            lines = cfg.isList(path) ? cfg.getStringList(path)
                    : List.of(cfg.getString(path, "&c[ChatGame] Missing: " + key));
        }

        // Apply replacements (alternating placeholder/value pairs)
        if (replacements.length > 0) {
            lines = lines.stream().map(line -> {
                String result = line;
                for (int i = 0; i + 1 < replacements.length; i += 2) {
                    result = result.replace(replacements[i], replacements[i + 1]);
                }
                return result;
            }).toList();
        }
        return lines;
    }

    private void broadcastAll(List<String> lines, String... replacements) {
        List<String> processed = lines;
        if (replacements.length > 0) {
            processed = lines.stream().map(line -> {
                String result = line;
                for (int i = 0; i + 1 < replacements.length; i += 2) {
                    result = result.replace(replacements[i], replacements[i + 1]);
                }
                return result;
            }).toList();
        }
        for (String line : processed) {
            Component comp = LegacyComponentSerializer.legacySection()
                    .deserialize(ColorUtil.colorize(line));
            Bukkit.getOnlinePlayers().forEach(p -> p.sendMessage(comp));
        }
    }
}
