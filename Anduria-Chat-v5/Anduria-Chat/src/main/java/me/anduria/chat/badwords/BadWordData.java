package me.anduria.chat.badwords;

import java.util.List;

/**
 * Immutable snapshot of the BadWords configuration loaded from badwords.yml.
 */
public record BadWordData(
        boolean      enabled,
        MatchMode    mode,
        List<String> blocked,
        List<String> whitelist
) {
    /** Match modes supported by the BadWords filter. */
    public enum MatchMode {
        /** Blocks if the message contains the bad word anywhere (case-insensitive). */
        CONTAINS,
        /** Blocks only if a standalone word in the message exactly equals the bad word. */
        EXACT;

        public static MatchMode fromString(String value) {
            try {
                return MatchMode.valueOf(value.toUpperCase());
            } catch (IllegalArgumentException e) {
                return CONTAINS; // safe default
            }
        }
    }
}
