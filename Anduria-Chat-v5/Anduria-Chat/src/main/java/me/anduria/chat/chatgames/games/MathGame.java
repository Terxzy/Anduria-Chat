package me.anduria.chat.chatgames.games;

import me.anduria.chat.AnduriaChat;
import me.anduria.chat.chatgames.ActiveGame;
import me.anduria.chat.chatgames.GameType;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class MathGame extends ActiveGame {

    public MathGame(AnduriaChat plugin) { super(plugin, GameType.MATH); }

    @Override
    public void start(Runnable onTimeout) {
        FileConfiguration cfg = plugin.getConfigManager().getConfig("chatgame-math");

        int min = cfg != null ? cfg.getInt("math.min-number", 1)   : 1;
        int max = cfg != null ? cfg.getInt("math.max-number", 100) : 100;
        List<String> operators = (cfg != null) ? cfg.getStringList("math.operators") : List.of("+");
        if (operators.isEmpty()) operators = List.of("+");

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        int a = rng.nextInt(min, max + 1);
        int b = rng.nextInt(min, max + 1);
        String op = operators.get(rng.nextInt(operators.size()));

        int result = switch (op) {
            case "+" -> a + b;
            case "-" -> { if (a < b) { int t = a; a = b; b = t; } yield a - b; }
            case "*" -> a * b;
            default  -> { op = "+"; yield a + b; }
        };

        correctAnswer = String.valueOf(result);

        broadcastLines(getMsgLines("math-question"), "%question%", a + " " + op + " " + b);
        scheduleTimeout(onTimeout);
    }

    @Override
    public boolean checkAnswer(String input) {
        return input != null && input.trim().equals(correctAnswer);
    }
}
