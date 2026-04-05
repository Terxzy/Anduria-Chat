package me.anduria.chat.badwords;

import io.papermc.paper.event.player.AsyncChatEvent;
import me.anduria.chat.AnduriaChat;
import me.anduria.chat.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Intercepts chat messages at LOW priority to check for blocked words.
 * Cancelled messages are skipped by the ChatListener (HIGHEST + ignoreCancelled).
 *
 * Permissions:
 *   anduria.chat.badwords.bypass — skips the filter entirely
 *   anduria.chat.badwords.alert  — receives staff alerts when a word is blocked
 */
public class BadWordListener implements Listener {

    private static final String PERM_BYPASS = "anduria.chat.badwords.bypass";
    private static final String PERM_ALERT  = "anduria.chat.badwords.alert";

    private final AnduriaChat    plugin;
    private final BadWordManager manager;

    public BadWordListener(AnduriaChat plugin) {
        this.plugin  = plugin;
        this.manager = plugin.getBadWordManager();
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = false)
    public void onChat(AsyncChatEvent event) {
        BadWordData data = manager.getData();
        if (!data.enabled()) return;

        Player player = event.getPlayer();

        // Bypass permission — staff/admins can say anything
        if (player.hasPermission(PERM_BYPASS)) return;

        String rawMessage = PlainTextComponentSerializer.plainText().serialize(event.message());
        String matchedWord = BadWordMatcher.findMatch(rawMessage, data);

        if (matchedWord == null) return; // clean message

        // Block the message
        event.setCancelled(true);

        // Notify the sender
        player.sendMessage(component(manager.getMessage("blocked-message")));

        // Alert staff (async-safe: sending messages to players is OK on async thread)
        String alertRaw = manager.getMessage("staff-alert")
                .replace("%player%",  player.getName())
                .replace("%word%",    matchedWord)
                .replace("%message%", rawMessage);

        Component alertComponent = LegacyComponentSerializer.legacySection().deserialize(alertRaw);

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission(PERM_ALERT)) {
                staff.sendMessage(alertComponent);
            }
        }
    }

    // -------------------------------------------------------------------------

    private Component component(String colorized) {
        return LegacyComponentSerializer.legacySection().deserialize(colorized);
    }
}
