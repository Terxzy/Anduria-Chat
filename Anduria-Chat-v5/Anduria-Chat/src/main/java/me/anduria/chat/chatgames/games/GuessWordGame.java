package me.anduria.chat.chatgames.games;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.chatgames.ActiveGame;
import me.anduria.chat.chatgames.GameType;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class GuessWordGame extends ActiveGame {

    public GuessWordGame(AnduriaChat plugin) { super(plugin, GameType.GUESS_WORD); }

    @Override
    public void start(Runnable onTimeout) {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-guess-word");
        List<String> words = (cfg != null) ? cfg.getStringList("guess-word.words") : List.of("minecraft");
        if (words.isEmpty()) words = List.of("minecraft");

        String word = words.get(ThreadLocalRandom.current().nextInt(words.size()));
        correctAnswer = word.toLowerCase();

        broadcastLines(getMsgLines("guess-word-question"), "%hint%", word);
        scheduleTimeout(onTimeout);
    }

    @Override
    public boolean checkAnswer(String input) {
        return input != null && input.trim().equalsIgnoreCase(correctAnswer);
    }
}
