package me.anduria.chat.chatgames.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import me.anduria.chat.AnduriaChat;
import me.anduria.chat.chatgames.ActiveGame;
import me.anduria.chat.chatgames.ChatGameManager;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Detects correct chat game answers from the async chat thread.
 *
 * Permission matrix:
 *   anduria.chat.chatgames.staff  — can participate and WIN (not affected by bypass)
 *   anduria.chat.chatgames.bypass — answers are IGNORED (testing mode)
 *   OP                            — can always participate and win
 *
 * Priority: NORMAL, ignoreCancelled=false
 *   So answers are detected even if the message was cancelled by BadWordListener.
 */
public class ChatGameListener implements Listener {

    private static final String PERM_BYPASS = "anduria.chat.chatgames.bypass";
    private static final String PERM_STAFF  = "anduria.chat.chatgames.staff";

    private final AnduriaChat     plugin;
    private final ChatGameManager manager;

    public ChatGameListener(AnduriaChat plugin) {
        this.plugin  = plugin;
        this.manager = plugin.getChatGameManager();
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = false)
    public void onChat(AsyncChatEvent event) {
        if (!manager.hasActiveGame()) return;

        Player player = event.getPlayer();

        // Bypass mode: answers ignored — UNLESS the player has staff permission or is OP
        // (staff permission overrides bypass so that staff can still win)
        boolean isStaff = player.isOp() || player.hasPermission(PERM_STAFF);
        if (!isStaff && player.hasPermission(PERM_BYPASS)) return;

        ActiveGame game = manager.getCurrentGame();
        if (game == null) return; // race guard

        String rawMessage = PlainTextComponentSerializer.plainText().serialize(event.message());
        if (!game.checkAnswer(rawMessage)) return;

        // Atomically claim the win — only one player can win
        if (!game.tryClaimWin()) return;

        // Hide correct answer from other players if configured
        if (manager.isHideAnswerEnabled()) {
            event.setCancelled(true);
        }

        // Delegate win processing to the main thread
        Bukkit.getScheduler().runTask(plugin, () -> manager.processWin(player, game));
    }
}
