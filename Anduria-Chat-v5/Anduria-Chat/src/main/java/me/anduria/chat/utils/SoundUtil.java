package me.anduria.chat.utils;

import me.anduria.chat.AnduriaChat;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Collection;

/**
 * Utility class for playing sounds to players.
 * Invalid sound names are logged as warnings without crashing.
 */
public final class SoundUtil {

    private SoundUtil() {}

    /**
     * Plays a sound to a single player.
     *
     * @param player    the target player
     * @param soundName the Bukkit sound name (e.g. "ENTITY_EXPERIENCE_ORB_PICKUP")
     * @param volume    playback volume (0.0 – 2.0)
     * @param pitch     playback pitch  (0.5 – 2.0)
     * @return true if the sound was valid and played, false otherwise
     */
    public static boolean playSound(Player player, String soundName, float volume, float pitch) {
        Sound sound = resolveSound(soundName);
        if (sound == null) return false;
        player.playSound(player.getLocation(), sound, volume, pitch);
        return true;
    }

    /**
     * Plays a sound to a collection of players.
     *
     * @return true if sound was valid, false on invalid name
     */
    public static boolean playSound(Collection<? extends Player> players,
                                    String soundName, float volume, float pitch) {
        Sound sound = resolveSound(soundName);
        if (sound == null) return false;
        for (Player p : players) {
            p.playSound(p.getLocation(), sound, volume, pitch);
        }
        return true;
    }

    // -------------------------------------------------------------------------

    private static Sound resolveSound(String soundName) {
        if (soundName == null || soundName.isBlank()) {
            warn("Sound name is empty.");
            return null;
        }
        try {
            return Sound.valueOf(soundName.toUpperCase());
        } catch (IllegalArgumentException e) {
            warn("Invalid sound name: '" + soundName + "'. "
                    + "Check https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Sound.html");
            return null;
        }
    }

    private static void warn(String message) {
        AnduriaChat.getInstance().getLogger().warning("[SoundUtil] " + message);
    }
}
