package me.anduria.chat.announcements;

/**
 * Immutable data record describing the sound settings of an announcement.
 * Use {@link #DISABLED} when the announcement has no sound configured.
 */
public record SoundAnnouncement(
        boolean enabled,
        String  type,
        float   volume,
        float   pitch
) {
    /** Sentinel value used when sound is absent or disabled in config. */
    public static final SoundAnnouncement DISABLED =
            new SoundAnnouncement(false, "", 1.0f, 1.0f);
}
