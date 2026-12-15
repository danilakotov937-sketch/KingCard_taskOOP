package king.sim;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import king.bot.Bot;
import king.rules.Contract;

/**
 * Турнир: много партий одних и тех же ботов и статистика. Партия номер i играется с зерном seed + i,
 * партии независимы, а боты ничего не хранят, поэтому параллельный запуск даёт тот же результат,
 * что последовательный (метод {@code toList()} сохраняет порядок партий).
 */
public class Tournament {

    /**
     * Итог одной партии.
     *
     * @param totals     итоговые очки игроков
     * @param dealPoints очки игроков по каждому кону
     * @param winners    победители партии
     */
    public record Result(int[] totals, List<int[]> dealPoints, List<Integer> winners) {
    }

    private final List<Bot> bots;
    private final long seed;
    private final List<Result> results;

    /**
     * Играет турнир.
     *
     * @param bots     боты по местам за столом
     * @param games    число партий
     * @param seed     зерно первой партии
     * @param parallel играть ли партии параллельно
     */
    public Tournament(List<Bot> bots, int games, long seed, boolean parallel) {
        this.bots = bots;
        this.seed = seed;
        IntStream numbers = IntStream.range(0, games);
        if (parallel) {
            numbers = numbers.parallel();
        }
        this.results = numbers
                .mapToObj(i -> Simulation.play(seed + i, bots))
                .map(game -> new Result(game.totals(), List.copyOf(game.dealPoints()), game.winners()))
                .toList();
    }

    /** Возвращает итоги всех партий по порядку. */
    public List<Result> results() {
        return results;
    }

    /**
     * Считает долю партий, выигранных игроком (при равенстве очков победителями считаются все лидеры).
     *
     * @param seat место за столом
     * @return доля от 0 до 1
     */
    public double winShare(int seat) {
        return results.stream().filter(r -> r.winners().contains(seat)).count() / (double) results.size();
    }

    /**
     * Считает долю партий, в которых победитель партии был лучшим и в этом коне.
     * Чем она выше, тем сильнее кон влияет на исход партии.
     *
     * @param contractIndex номер кона в партии, с нуля
     * @return доля от 0 до 1
     */
    public double winnerMatch(int contractIndex) {
        long hits = results.stream()
                .filter(r -> {
                    int[] points = r.dealPoints().get(contractIndex);
                    int best = Arrays.stream(points).max().getAsInt();
                    return r.winners().stream().anyMatch(w -> points[w] == best);
                })
                .count();
        return hits / (double) results.size();
    }

    /** Возвращает статистику турнира в виде текста. */
    public String report() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Турнир: %d партий, зерно %d%n%n", results.size(), seed));
        sb.append(String.format("%-7s %-12s %s%n", "Место", "Бот", "Побед, %"));
        for (int seat = 0; seat < bots.size(); seat++) {
            sb.append(String.format("%-7d %-12s %.1f%n", seat, bots.get(seat).name(), winShare(seat) * 100));
        }
        sb.append(String.format("%n%-30s %s%n", "Кон", "Лучший в коне выиграл партию, %"));
        List<Contract> contracts = Contract.standardTen();
        for (int i = 0; i < contracts.size(); i++) {
            sb.append(String.format("%-30s %.1f%n", contracts.get(i).title(), winnerMatch(i) * 100));
        }
        return sb.toString();
    }
}
