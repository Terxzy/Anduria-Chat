package me.anduria.chat.badwords;

import java.util.List;

/**
 * Pure matching logic for the BadWords system.
 * Stateless — all data is passed in.
 */
public final class BadWordMatcher {

    private BadWordMatcher() {}

    /**
     * Checks if the given message contains a blocked word according to the
     * provided {@link BadWordData}.
     *
     * @param message the raw chat message (plain text)
     * @param data    the current bad-word configuration
     * @return the first matched bad word, or {@code null} if none was found
     */
    public static String findMatch(String message, BadWordData data) {
        if (!data.enabled() || message == null || message.isBlank()) return null;

        String lower = message.toLowerCase();

        for (String bad : data.blocked()) {
            String badLower = bad.toLowerCase();

            if (isWhitelisted(lower, badLower, data.whitelist())) continue;

            boolean matched = switch (data.mode()) {
                case CONTAINS -> lower.contains(badLower);
                case EXACT    -> containsExactWord(lower, badLower);
            };

            if (matched) return bad;
        }

        return null; // clean message
    }

    // -------------------------------------------------------------------------

    /**
     * Returns true if any whitelisted term covers the occurrence of {@code bad}
     * in the message, i.e., the bad word only appears as part of a whitelisted word.
     */
    private static boolean isWhitelisted(String messageLower, String badLower,
                                         List<String> whitelist) {
        for (String wl : whitelist) {
            String wlLower = wl.toLowerCase();
            // If the whitelisted term itself contains the bad word AND the message
            // only contains the bad word as part of the whitelisted term, allow it.
            if (wlLower.contains(badLower) && messageLower.contains(wlLower)) {
                // Check that every occurrence of the bad word is inside a whitelisted word
                String stripped = messageLower.replace(wlLower, "");
                if (!stripped.contains(badLower)) return true;
            }
            // Also: if the message word exactly equals a whitelisted word, allow it
            if (messageLower.contains(wlLower)) {
                String[] words = messageLower.split("\\s+");
                for (String w : words) {
                    if (w.equals(badLower) && wlLower.equals(badLower)) return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns true if the message contains {@code word} as a standalone token
     * (split by whitespace).
     */
    private static boolean containsExactWord(String messageLower, String word) {
        for (String token : messageLower.split("\\s+")) {
            if (token.equals(word)) return true;
        }
        return false;
    }
}
