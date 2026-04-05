package me.anduria.chat.announcements;

import me.anduria.chat.AnduriaChat;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manages the lifecycle of all announcement tasks.
 *
 * <p>Always call {@link #stopAll()} before {@link #startAll()} to guarantee
 * no duplicate tasks are created across reloads.</p>
 */
public class AnnouncementManager {

    private final AnduriaChat        plugin;
    private final AnnouncementLoader loader;

    /** Currently running tasks, keyed by announcement id. */
    private final Map<String, AnnouncementTask> activeTasks = new LinkedHashMap<>();

    public AnnouncementManager(AnduriaChat plugin) {
        this.plugin = plugin;
        this.loader = new AnnouncementLoader(plugin);
    }

    /**
     * Stops all existing tasks and starts fresh ones from the current config.
     * Safe to call on reload.
     */
    public void startAll() {
        stopAll(); // prevent duplicate tasks

        Map<String, AnnouncementData> announcements = loader.load();

        for (Map.Entry<String, AnnouncementData> entry : announcements.entrySet()) {
            AnnouncementTask task = new AnnouncementTask(plugin, entry.getValue());
            task.start();
            activeTasks.put(entry.getKey(), task);
        }

        plugin.getLogger().info("[AnnouncementManager] Started "
                + activeTasks.size() + " announcement(s).");
    }

    /**
     * Cancels every active announcement task and clears the internal map.
     */
    public void stopAll() {
        for (AnnouncementTask task : activeTasks.values()) {
            task.stop();
        }
        activeTasks.clear();
    }

    /** Returns an unmodifiable view of the currently running tasks. */
    public Map<String, AnnouncementTask> getActiveTasks() {
        return java.util.Collections.unmodifiableMap(activeTasks);
    }
}
