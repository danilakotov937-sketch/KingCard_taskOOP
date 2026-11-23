package king.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Взятка: карты, которые игроки кладут за один круг. */
public class Trick {
    /** Число игроков, то есть карт во взятке. */
    public static final int PLAYERS = 4;

    /**
     * Одна карта во взятке.
     *
     * @param seat игрок
     * @param card карта
     */
    public record Play(int seat, Card card) {
    }

    private final List<Play> plays = new ArrayList<>();
    private final Suit trump;

    /**
     * Создаёт пустую взятку.
     *
     * @param trump козырь или null
     */
    public Trick(Suit trump) {
        this.trump = trump;
    }

    /**
     * Кладёт карту во взятку.
     *
     * @param seat игрок
     * @param card карта
     */
    public void add(int seat, Card card) {
        if (isComplete()) {
            throw new IllegalStateException("Взятка уже полная");
        }
        plays.add(new Play(seat, card));
    }

    /** Проверяет, что все игроки уже положили карты. */
    public boolean isComplete() {
        return plays.size() == PLAYERS;
    }

    /** Проверяет, что в взятке ещё нет карт. */
    public boolean isEmpty() {
        return plays.isEmpty();
    }

    /** Возвращает масть первой карты или null, если взятка пуста. */
    public Suit ledSuit() {
        return plays.isEmpty() ? null : plays.get(0).card().suit();
    }

    /** Возвращает карты взятки в порядке хода. */
    public List<Card> cards() {
        return plays.stream().map(Play::card).toList();
    }

    /**
     * Определяет, кто взял взятку.
     *
     * @return номер игрока
     * @throws IllegalStateException если взятка не полная
     */
    public int winner() {
        if (!isComplete()) {
            throw new IllegalStateException("Взятка ещё не закончена");
        }
        Comparator<Card> order = CardOrder.forTrick(ledSuit(), trump);
        Play best = plays.get(0);
        for (Play p : plays) {
            if (order.compare(p.card(), best.card()) > 0) {
                best = p;
            }
        }
        return best.seat();
    }
}
