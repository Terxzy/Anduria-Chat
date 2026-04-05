package me.anduria.chat.chatgames.rewards;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.utils.ColorUtil;
import me.anduria.chat.utils.PlaceholderUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Executes a {@link RewardData} for a winning player:
 * <ol>
 *   <li>Sends all configured messages to the player.</li>
 *   <li>Dispatches all configured commands as the console.</li>
 * </ol>
 *
 * Must be called on the <strong>main server thread</strong>.
 */
public class RewardExecutor {

    private final AnduriaChat plugin;

    public RewardExecutor(AnduriaChat plugin) {
        this.plugin = plugin;
    }

    /**
     * Executes the reward for the given player.
     *
     * @param player the winning player
     * @param reward the reward to execute
     */
    public void execute(Player player, RewardData reward) {
        sendMessages(player, reward);
        dispatchCommands(player, reward);
    }

    // -------------------------------------------------------------------------

    private void sendMessages(Player player, RewardData reward) {
        for (String raw : reward.messages()) {
            // Apply PlaceholderAPI + Vault + colorize
            String processed = PlaceholderUtil.applyPlaceholders(player, raw, plugin);
            processed = ColorUtil.colorize(processed);
            Component comp = LegacyComponentSerializer.legacySection().deserialize(processed);
            player.sendMessage(comp);
        }
    }

    private void dispatchCommands(Player player, RewardData reward) {
        for (String cmd : reward.commands()) {
            // Replace %player% with actual player name; never use /say
            String resolved = cmd.replace("%player%", player.getName());
            try {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), resolved);
            } catch (Exception e) {
                plugin.getLogger().warning(
                        "[RewardExecutor] Failed to execute command '" + resolved + "': " + e.getMessage());
            }
        }
    }
}
