package me.anduria.chat.chatgames;

import java.util.Arrays;
import java.util.Optional;

/**
 * Enumeration of all available chat game types.
 * {@link #getConfigKey()} is used as the YAML section key in individual game config files.
 */
public enum GameType {

    MATH("math",           "Matematika"),
    GUESS_WORD("guess-word",   "Uhodni slovo"),
    COPY_TEXT("copy-text",    "Přepiš text"),
    SCRAMBLED("scrambled",    "Rozházená písmena"),
    HIDDEN_WORD("hidden-word", "Skryté slovo");

    // -------------------------------------------------------------------------

    private final String configKey;
    private final String displayName;

    GameType(String configKey, String displayName) {
        this.configKey   = configKey;
        this.displayName = displayName;
    }

    /** Key used in YAML config files and as the argument to /chatgame start. */
    public String getConfigKey() {
        return configKey;
    }

    /** Human-readable name for use in messages. */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Resolves a {@link GameType} from a config key string (case-insensitive).
     *
     * @param key the string to match against config keys
     * @return an {@link Optional} containing the matching type, or empty if none matches
     */
    public static Optional<GameType> fromKey(String key) {
        if (key == null) return Optional.empty();
        return Arrays.stream(values())
                .filter(t -> t.configKey.equalsIgnoreCase(key))
                .findFirst();
    }

    @Override
    public String toString() {
        return configKey;
    }
}
