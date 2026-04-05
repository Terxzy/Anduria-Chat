package me.anduria.chat.chatgames.rewards;

import java.util.List;

/**
 * Immutable record representing a single configurable reward option.
 *
 * @param id       the config key (used only for logging)
 * @param chance   weight used in the weighted-random selection (need not sum to 100)
 * @param messages lines sent to the winning player (colorized)
 * @param commands console commands executed with %player% replaced by the winner's name
 */
public record RewardData(
        String       id,
        double       chance,
        List<String> messages,
        List<String> commands
) {}
