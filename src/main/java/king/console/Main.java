package king.console;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import king.bot.Bot;
import king.game.GameEvent;
import king.game.KingGame;
import king.model.Card;
import king.rules.Contract;
import king.sim.Simulation;
import king.sim.Tournament;
import king.storage.GameStorage;

/**
 * Консольное приложение. Режимы:
 * <ul>
 *   <li>{@code demo [зерно] [файл]} — играют четыре бота, если указан файл, партия сохраняется в JSON;</li>
 *   <li>{@code human [зерно] [файл]} — игрок 0 это вы, остальные боты;</li>
 *   <li>{@code load файл} — загружает партию из JSON и печатает её журнал;</li>
 *   <li>{@code tournament [партий] [зерно]} — турнир ботов и статистика.</li>
 * </ul>
 */
public class Main {

    /**
     * Точка входа.
     *
     * @param args режим и его параметры
     * @throws IOException если не удалось прочитать или записать файл
     */
    public static void main(String[] args) throws IOException {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        String mode = args.length > 0 ? args[0] : "demo";
        if (mode.equals("tournament")) {
            int games = args.length > 1 ? Integer.parseInt(args[1]) : 1000;
            long seed = args.length > 2 ? Long.parseLong(args[2]) : 42;
            out.println(new Tournament(Simulation.defaultBots(), games, seed, true).report());
        } else if (mode.equals("load")) {
            KingGame game = GameStorage.load(Path.of(args[1]));
            game.events().forEach(e -> out.println(e.text()));
        } else {
            long seed = args.length > 1 ? Long.parseLong(args[1]) : 42;
            Path file = args.length > 2 ? Path.of(args[2]) : null;
            play(mode.equals("human"), seed, file, out);
        }
    }

    private static void play(boolean human, long seed, Path file, PrintStream out) throws IOException {
        KingGame game = new KingGame(Simulation.dealRng(seed), Contract.standardTen());
        Random botRng = Simulation.botRng(seed);
        List<Bot> bots = Simulation.defaultBots();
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
                    : bots.get(seat).choose(game.currentDeal(), moves, botRng);
            game.play(seat, card);
        }
        if (file != null) {
            GameStorage.save(game, seed, file);
            out.println("Партия сохранена в " + file);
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
