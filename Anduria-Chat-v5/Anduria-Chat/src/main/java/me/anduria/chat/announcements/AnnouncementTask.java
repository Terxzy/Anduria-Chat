package me.anduria.chat.announcements;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.utils.ColorUtil;
import me.anduria.chat.utils.SoundUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Collection;

/**
 * A self-contained repeating task for one announcement.
 * Each {@link AnnouncementData} gets its own {@link AnnouncementTask} instance.
 *
 * <p>Call {@link #start()} once and {@link #stop()} before re-scheduling
 * to prevent duplicate task chains.</p>
 */
public class AnnouncementTask {

    private final AnduriaChat    plugin;
    private final AnnouncementData data;

    private BukkitTask task;

    public AnnouncementTask(AnduriaChat plugin, AnnouncementData data) {
        this.plugin = plugin;
        this.data   = data;
    }

    /**
     * Schedules this announcement on the Bukkit scheduler.
     * The first broadcast occurs after one full interval, not immediately.
     */
    public void start() {
        if (task != null) stop(); // safety guard

        long ticks = data.intervalSeconds() * 20L;
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::broadcast, ticks, ticks);
    }

    /**
     * Cancels the scheduled task. Safe to call even if not started.
     */
    public void stop() {
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
        task = null;
    }

    public boolean isRunning() {
        return task != null && !task.isCancelled();
    }

    public String getId() {
        return data.id();
    }

    // -------------------------------------------------------------------------

    private void broadcast() {
        // Broadcast each message line
        for (String line : data.messages()) {
            Component component = LegacyComponentSerializer.legacySection()
                    .deserialize(ColorUtil.colorize(line));
            sendToAll(component);
        }

        // Play sound if configured
        SoundAnnouncement sound = data.sound();
        if (sound.enabled()) {
            Collection<? extends Player> players = Bukkit.getOnlinePlayers();
            boolean ok = SoundUtil.playSound(players, sound.type(), sound.volume(), sound.pitch());
            if (!ok) {
                plugin.getLogger().warning(
                        "[Announcement:" + data.id() + "] Invalid sound '" + sound.type()
                        + "' — announcement was still sent.");
            }
        }
    }

    /**
     * Sends a component to every online player.
     * Console is intentionally excluded (announcements are player-facing).
     */
    private void sendToAll(Component component) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(component);
        }
    }
}
