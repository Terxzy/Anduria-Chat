package me.anduria.chat.chatgames.games;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.chatgames.ActiveGame;
import me.anduria.chat.chatgames.GameType;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class HiddenWordGame extends ActiveGame {

    public HiddenWordGame(AnduriaChat plugin) { super(plugin, GameType.HIDDEN_WORD); }

    @Override
    public void start(Runnable onTimeout) {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-hidden-word");
        List<String> words  = (cfg != null) ? cfg.getStringList("hidden-word.words") : List.of("minecraft");
        int minHidden        = (cfg != null) ? cfg.getInt("hidden-word.min-hidden", 2) : 2;
        int maxHidden        = (cfg != null) ? cfg.getInt("hidden-word.max-hidden", 4) : 4;
        if (words.isEmpty()) words = List.of("minecraft");

        String word = words.get(ThreadLocalRandom.current().nextInt(words.size()));
        correctAnswer = word.toLowerCase();

        int hideCount = ThreadLocalRandom.current().nextInt(
                Math.min(minHidden, word.length()),
                Math.min(maxHidden, word.length()) + 1);

        broadcastLines(getMsgLines("hidden-word-question"), "%hidden%", buildDisplay(word, hideCount));
        scheduleTimeout(onTimeout);
    }

    @Override
    public boolean checkAnswer(String input) {
        return input != null && input.trim().equalsIgnoreCase(correctAnswer);
    }

    private String buildDisplay(String word, int hideCount) {
        List<Integer> indices = new ArrayList<>(word.length());
        for (int i = 0; i < word.length(); i++) indices.add(i);
        Collections.shuffle(indices, ThreadLocalRandom.current());
        List<Integer> hidden = indices.subList(0, Math.min(hideCount, word.length()));

        char[] display = word.toCharArray();
        for (int idx : hidden) display[idx] = '_';

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < display.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(display[i]);
        }
        return sb.toString();
    }
}
