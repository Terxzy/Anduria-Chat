package me.anduria.chat.chatgames.games;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.chatgames.ActiveGame;
import me.anduria.chat.chatgames.GameType;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class CopyTextGame extends ActiveGame {

    public CopyTextGame(AnduriaChat plugin) { super(plugin, GameType.COPY_TEXT); }

    @Override
    public void start(Runnable onTimeout) {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-copy-text");
        List<String> texts = (cfg != null) ? cfg.getStringList("copy-text.texts") : List.of("Anduria");
        if (texts.isEmpty()) texts = List.of("Anduria");

        String text = texts.get(ThreadLocalRandom.current().nextInt(texts.size()));
        correctAnswer = text; // case-sensitive exact match

        broadcastLines(getMsgLines("copy-text-question"), "%text%", text);
        scheduleTimeout(onTimeout);
    }

    @Override
    public boolean checkAnswer(String input) {
        return input != null && input.trim().equals(correctAnswer);
    }
}
