package me.anduria.chat.announcements;

import java.util.List;

/**
 * Immutable data record for a single announcement loaded from
 * {@code announcements/announcements.yml}.
 *
 * @param id              the config key used to identify this announcement
 * @param intervalSeconds how often (in seconds) the messages are broadcast
 * @param messages        the lines to broadcast (empty string = blank line)
 * @param sound           the sound to play alongside the messages
 */
public record AnnouncementData(
        String              id,
        int                 intervalSeconds,
        List<String>        messages,
        SoundAnnouncement   sound
) {}
