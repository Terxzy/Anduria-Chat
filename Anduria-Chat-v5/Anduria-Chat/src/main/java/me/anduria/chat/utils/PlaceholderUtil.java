package me.anduria.chat.utils;

import me.anduria.chat.AnduriaChat;
import net.milkbowl.vault.chat.Chat;
import org.bukkit.entity.Player;

/**
 * Handles PlaceholderAPI and Vault placeholder replacements.
 * Designed to work gracefully when either/both are absent.
 */
public final class PlaceholderUtil {

    private static boolean papiEnabled = false;

    private PlaceholderUtil() {}

    /**
     * Called on plugin enable to detect available integrations.
     */
    public static void setup(AnduriaChat plugin) {
        papiEnabled = plugin.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI");
        if (papiEnabled) {
            plugin.getLogger().info("[Integration] PlaceholderAPI found — placeholder support enabled.");
        } else {
            plugin.getLogger().info("[Integration] PlaceholderAPI not found — skipping PAPI placeholders.");
        }
    }

    /**
     * Applies all placeholders to the given text for the given player.
     *
     * Order of processing:
     *   1. Manual replacements (%player%, %world%, %message% are handled by ChatFormatter before this)
     *   2. PlaceholderAPI (handles %papi_placeholder% patterns from extensions)
     *   3. Vault prefix/suffix/rank
     *
     * @param player the player context
     * @param text   the text to process
     * @param plugin the plugin instance
     * @return processed text
     */
    public static String applyPlaceholders(Player player, String text, AnduriaChat plugin) {
        if (text == null) return "";

        // Step 1: PlaceholderAPI
        if (papiEnabled) {
            try {
                text = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, text);
            } catch (Exception e) {
                plugin.getLogger().warning("[PlaceholderUtil] PAPI error: " + e.getMessage());
            }
        }

        // Step 2: Vault prefix / suffix / rank
        Chat vaultChat = plugin.getVaultChat();
        if (vaultChat != null) {
            try {
                String prefix = vaultChat.getPlayerPrefix(player);
                String suffix = vaultChat.getPlayerSuffix(player);
                String rank   = vaultChat.getPrimaryGroup(player);

                text = text.replace("%prefix%",     prefix != null ? prefix : "");
                text = text.replace("%suffix%",     suffix != null ? suffix : "");
                text = text.replace("%vault_rank%", rank   != null ? rank   : "");
            } catch (Exception e) {
                plugin.getLogger().warning("[PlaceholderUtil] Vault error: " + e.getMessage());
                text = text.replace("%prefix%", "").replace("%suffix%", "").replace("%vault_rank%", "");
            }
        } else {
            // No Vault — clear placeholders so they don't appear raw in chat
            text = text.replace("%prefix%", "").replace("%suffix%", "").replace("%vault_rank%", "");
        }

        return text;
    }

    public static boolean isPapiEnabled() {
        return papiEnabled;
    }
}
