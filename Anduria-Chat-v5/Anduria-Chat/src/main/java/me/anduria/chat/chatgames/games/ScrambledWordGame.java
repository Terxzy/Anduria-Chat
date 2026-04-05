package me.anduria.chat.chatgames.games;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.chatgames.ActiveGame;
import me.anduria.chat.chatgames.GameType;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class ScrambledWordGame extends ActiveGame {

    public ScrambledWordGame(AnduriaChat plugin) { super(plugin, GameType.SCRAMBLED); }

    @Override
    public void start(Runnable onTimeout) {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-scrambled");
        List<String> words = (cfg != null) ? cfg.getStringList("scrambled.words") : List.of("minecraft");
        if (words.isEmpty()) words = List.of("minecraft");

        String word = words.get(ThreadLocalRandom.current().nextInt(words.size()));
        correctAnswer = word.toLowerCase();

        broadcastLines(getMsgLines("scrambled-question"), "%scrambled%", scramble(word));
        scheduleTimeout(onTimeout);
    }

    @Override
    public boolean checkAnswer(String input) {
        return input != null && input.trim().equalsIgnoreCase(correctAnswer);
    }

    private String scramble(String word) {
        if (word.length() <= 1) return word;
        List<Character> chars = new ArrayList<>(word.length());
        for (char c : word.toCharArray()) chars.add(c);
        String result;
        int attempts = 0;
        do {
            Collections.shuffle(chars, ThreadLocalRandom.current());
            StringBuilder sb = new StringBuilder(chars.size());
            for (char c : chars) sb.append(c);
            result = sb.toString();
        } while (result.equalsIgnoreCase(word) && ++attempts < 20);
        return result;
    }
}
