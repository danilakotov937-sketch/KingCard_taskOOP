package king.console;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import king.game.GameEvent;
import king.game.KingGame;
import king.model.Card;
import king.rules.Contract;

/**
 * Консольное приложение. Запуск: {@code demo [зерно]} — играют четыре бота,
 * {@code human [зерно]} — игрок 0 это вы, остальные боты. Бот ходит случайной допустимой картой.
 */
public class Main {

    /**
     * Точка входа.
     *
     * @param args режим (demo или human) и необязательное зерно генератора
     */
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        boolean human = args.length > 0 && args[0].equals("human");
        long seed = args.length > 1 ? Long.parseLong(args[1]) : 42;

        Random rng = new Random(seed);
        KingGame game = new KingGame(rng, Contract.standardTen());
        Scanner in = new Scanner(System.in);
        out.println("Кинг, зерно " + seed);

        int printed = 0;
        while (true) {
            List<GameEvent> events = game.events();
            for (; printed < events.size(); printed++) {
                out.println(events.get(printed).text());
            }
            if (game.isFinished()) {
                break;
            }
            int seat = game.currentSeat();
            List<Card> moves = game.legalMoves(seat);
            Card card = (human && seat == 0) ? askHuman(game, moves, in, out)
                    : moves.get(rng.nextInt(moves.size()));
            game.play(seat, card);
        }
    }

    private static Card askHuman(KingGame game, List<Card> moves, Scanner in, PrintStream out) {
        out.println("Стол: " + game.currentDeal().table());
        out.println("Ваша рука: " + game.currentDeal().hand(0));
        for (int i = 0; i < moves.size(); i++) {
            out.println("  " + (i + 1) + ") " + moves.get(i));
        }
        while (true) {
            out.print("Номер карты: ");
            String line = in.nextLine().trim();
            if (line.matches("\\d+") && Integer.parseInt(line) >= 1 && Integer.parseInt(line) <= moves.size()) {
                return moves.get(Integer.parseInt(line) - 1);
            }
            out.println("Введите число от 1 до " + moves.size());
        }
    }
}
