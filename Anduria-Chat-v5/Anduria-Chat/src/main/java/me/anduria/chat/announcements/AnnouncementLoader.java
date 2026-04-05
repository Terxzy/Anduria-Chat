package me.anduria.chat.announcements;

import me.anduria.chat.AnduriaChat;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses {@code announcements/announcements.yml} and produces
 * a map of {@link AnnouncementData} objects, one per enabled announcement.
 */
public class AnnouncementLoader {

    private final AnduriaChat plugin;

    public AnnouncementLoader(AnduriaChat plugin) {
        this.plugin = plugin;
    }

    /**
     * Loads all enabled announcements from the config.
     *
     * @return ordered map of id → {@link AnnouncementData}
     */
    public Map<String, AnnouncementData> load() {
        Map<String, AnnouncementData> result = new LinkedHashMap<>();

        FileConfiguration config = plugin.getConfigManager().getConfig("announcements");
        if (config == null) {
            plugin.getLogger().warning("[AnnouncementLoader] announcements.yml not loaded.");
            return result;
        }

        ConfigurationSection root = config.getConfigurationSection("announcements");
        if (root == null) {
            plugin.getLogger().warning("[AnnouncementLoader] 'announcements' section missing in announcements.yml.");
            return result;
        }

        for (String id : root.getKeys(false)) {
            ConfigurationSection sec = root.getConfigurationSection(id);
            if (sec == null) continue;

            boolean enabled = sec.getBoolean("enabled", true);
            if (!enabled) continue;

            int interval = Math.max(1, sec.getInt("interval", 300));

            List<String> messages = new ArrayList<>(sec.getStringList("messages"));

            SoundAnnouncement sound = parseSound(sec);

            result.put(id, new AnnouncementData(id, interval, Collections.unmodifiableList(messages), sound));
        }

        return result;
    }

    // -------------------------------------------------------------------------

    private SoundAnnouncement parseSound(ConfigurationSection parent) {
        ConfigurationSection soundSec = parent.getConfigurationSection("sound");
        if (soundSec == null) return SoundAnnouncement.DISABLED;

        boolean enabled = soundSec.getBoolean("enabled", false);
        if (!enabled) return SoundAnnouncement.DISABLED;

        String type   = soundSec.getString("type", "");
        float  volume = (float) soundSec.getDouble("volume", 1.0);
        float  pitch  = (float) soundSec.getDouble("pitch",  1.0);

        if (type == null || type.isBlank()) {
            plugin.getLogger().warning("[AnnouncementLoader] Announcement has sound enabled but no 'type' set.");
            return SoundAnnouncement.DISABLED;
        }

        return new SoundAnnouncement(true, type, volume, pitch);
    }
}
