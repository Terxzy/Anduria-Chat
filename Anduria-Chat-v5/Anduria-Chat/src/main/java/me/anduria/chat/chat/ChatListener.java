package me.anduria.chat.chat;

import io.papermc.paper.event.player.AsyncChatEvent;
import me.anduria.chat.AnduriaChat;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Listens to Paper's {@link AsyncChatEvent} and applies the configured
 * chat format from {@link ChatFormatManager}.
 *
 * Runs at HIGHEST priority so we override other plugins' renderers,
 * but still respect cancellation from anti-spam / mute plugins.
 */
public class ChatListener implements Listener {

    private final AnduriaChat plugin;
    private final ChatFormatter formatter;

    public ChatListener(AnduriaChat plugin) {
        this.plugin = plugin;
        this.formatter = plugin.getChatFormatter();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        ChatFormatManager mgr = plugin.getChatFormatManager();

        if (!mgr.isEnabled()) return;

        Player player = event.getPlayer();

        // Extract plain text from the Adventure Component the player sent
        String rawMessage = PlainTextComponentSerializer.plainText().serialize(event.message());

        // Build the fully formatted §-colorized string
        String formatted = formatter.format(player, rawMessage, mgr.getFormat());

        // Convert to Adventure Component
        Component component = LegacyComponentSerializer.legacySection().deserialize(formatted);

        // Replace the default chat renderer with our formatted component
        event.renderer((source, sourceDisplayName, message, viewer) -> component);
    }
}
