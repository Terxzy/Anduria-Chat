package me.anduria.chat.chatgames.rewards;

import me.anduria.chat.AnduriaChat;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Loads reward definitions from {@code chatgames/rewards.yml} and picks
 * one at random using weighted probability.
 */
public class RewardManager {

    private final AnduriaChat    plugin;
    private List<RewardData>     rewards = new ArrayList<>();

    public RewardManager(AnduriaChat plugin) {
        this.plugin = plugin;
        reload();
    }

    /**
     * Reloads all rewards from the config. Safe to call on plugin reload.
     */
    public void reload() {
        rewards = new ArrayList<>();

        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-rewards");
        if (cfg == null) {
            plugin.getLogger().warning("[RewardManager] rewards.yml not loaded — no rewards will be given.");
            return;
        }

        ConfigurationSection root = cfg.getConfigurationSection("rewards");
        if (root == null) {
            plugin.getLogger().warning("[RewardManager] 'rewards' section missing in rewards.yml.");
            return;
        }

        for (String key : root.getKeys(false)) {
            ConfigurationSection sec = root.getConfigurationSection(key);
            if (sec == null) continue;

            double       chance   = sec.getDouble("chance", 1.0);
            List<String> messages = Collections.unmodifiableList(sec.getStringList("messages"));
            List<String> commands = Collections.unmodifiableList(sec.getStringList("commands"));

            rewards.add(new RewardData(key, chance, messages, commands));
        }

        plugin.getLogger().info("[RewardManager] Loaded " + rewards.size() + " reward(s).");
    }

    /**
     * Picks one reward using weighted-random selection based on {@link RewardData#chance()}.
     *
     * @return the selected reward, or {@link Optional#empty()} if no rewards are defined
     */
    public Optional<RewardData> pickReward() {
        if (rewards.isEmpty()) return Optional.empty();

        double totalWeight = rewards.stream().mapToDouble(RewardData::chance).sum();
        if (totalWeight <= 0) return Optional.of(rewards.get(0)); // fallback

        double roll       = ThreadLocalRandom.current().nextDouble(totalWeight);
        double cumulative = 0.0;

        for (RewardData reward : rewards) {
            cumulative += reward.chance();
            if (roll < cumulative) return Optional.of(reward);
        }

        // Fallback (should never be reached due to floating-point edge cases)
        return Optional.of(rewards.get(rewards.size() - 1));
    }

    public List<RewardData> getRewards() {
        return Collections.unmodifiableList(rewards);
    }
}
