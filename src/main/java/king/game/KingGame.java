package king.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import king.model.Card;
import king.model.CardOrder;
import king.model.Rank;
import king.model.Suit;
import king.model.Trick;
import king.rules.Contract;

/**
 * Партия в «Кинг»: четыре игрока, колода из 32 карт, по одной раздаче на каждый кон.
 * Класс ничего не печатает — он меняет состояние и пишет события в журнал.
 */
public class KingGame {
    private final Random rng;
    private final List<Contract> contracts;
    private final int[] totals = new int[Trick.PLAYERS];
    private final List<GameEvent> events = new ArrayList<>();
    private final List<Card> moves = new ArrayList<>();
    private final List<int[]> dealPoints = new ArrayList<>();
    private Deal deal;
    private int dealIndex = 0;
    private boolean finished = false;

    /**
     * Создаёт партию и сразу сдаёт первый кон.
     *
     * @param rng       единственный генератор случайных чисел (определяет тасовку)
     * @param contracts коны в порядке розыгрыша
     */
    public KingGame(Random rng, List<Contract> contracts) {
        if (contracts.isEmpty()) {
            throw new IllegalArgumentException("Нужен хотя бы один кон");
        }
        this.rng = rng;
        this.contracts = contracts;
        startDeal();
    }

    /** Возвращает журнал событий партии (только для чтения). */
    public List<GameEvent> events() {
        return Collections.unmodifiableList(events);
    }

    /** Возвращает все сыгранные карты по порядку (журнал ходов; игрока определяют правила). */
    public List<Card> moves() {
        return Collections.unmodifiableList(moves);
    }

    /** Возвращает очки игроков за каждый завершённый кон. */
    public List<int[]> dealPoints() {
        return Collections.unmodifiableList(dealPoints);
    }

    /** Проверяет, что все коны сыграны. */
    public boolean isFinished() {
        return finished;
    }

    /** Возвращает игрока, чей сейчас ход. */
    public int currentSeat() {
        return deal.currentSeat();
    }

    /** Возвращает текущую раздачу. */
    public Deal currentDeal() {
        return deal;
    }

    /** Возвращает суммарные очки игроков. */
    public int[] totals() {
        return totals.clone();
    }

    /**
     * Возвращает допустимые карты игрока.
     *
     * @param seat игрок
     * @return допустимые карты
     */
    public List<Card> legalMoves(int seat) {
        return finished ? List.of() : deal.legalMoves(seat);
    }

    /** Возвращает победителей: игроков с наибольшим счётом (при равенстве их несколько). */
    public List<Integer> winners() {
        int max = Arrays.stream(totals).max().getAsInt();
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < totals.length; i++) {
            if (totals[i] == max) {
                result.add(i);
            }
        }
        return result;
    }

    /**
     * Делает ход. Конец раздачи и партии обрабатывается автоматически.
     *
     * @param seat игрок
     * @param card карта
     * @throws IllegalMoveException если ход недопустим или партия закончена
     */
    public void play(int seat, Card card) {
        if (finished) {
            throw new IllegalMoveException("Партия уже закончена");
        }
        deal.play(seat, card);
        moves.add(card);
        if (deal.isFinished()) {
            finishDeal();
        }
    }

    private void finishDeal() {
        int[] points = deal.points();
        dealPoints.add(points);
        for (int i = 0; i < totals.length; i++) {
            totals[i] += points[i];
        }
        events.add(new GameEvent(GameEvent.Type.DEAL_END,
                "итог кона: " + Arrays.toString(points) + ", всего: " + Arrays.toString(totals)));
        dealIndex++;
        if (dealIndex == contracts.size()) {
            finished = true;
            events.add(new GameEvent(GameEvent.Type.GAME_END,
                    "Партия окончена. Очки: " + Arrays.toString(totals) + ", победитель(и): " + winners()));
        } else {
            startDeal();
        }
    }

    private void startDeal() {
        Contract contract = contracts.get(dealIndex);
        int dealer = dealIndex % Trick.PLAYERS;
        int first = (dealer + 1) % Trick.PLAYERS;

        List<Card> deck = new ArrayList<>();
        for (Suit s : Suit.values()) {
            for (Rank r : Rank.values()) {
                deck.add(new Card(s, r));
            }
        }
        Collections.shuffle(deck, rng);

        List<List<Card>> hands = new ArrayList<>();
        for (int i = 0; i < Trick.PLAYERS; i++) {
            hands.add(new ArrayList<>());
        }
        for (int k = 0; k < deck.size(); k++) {
            hands.get((first + k) % Trick.PLAYERS).add(deck.get(k));
        }
        hands.forEach(h -> h.sort(CardOrder.HAND));

        // козырь — масть последней сданной карты (она достаётся сдающему)
        Suit trump = contract.usesTrump() ? deck.get(deck.size() - 1).suit() : null;
        deal = new Deal(contract, trump, hands, first, events);
        events.add(new GameEvent(GameEvent.Type.DEAL_START, "=== Кон " + (dealIndex + 1) + ": " + contract.title()
                + " (сдаёт игрок " + dealer + ")" + (trump == null ? "" : ", козырь " + trump.symbol())));
    }
}
