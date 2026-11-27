package king.game;

import java.util.ArrayList;
import java.util.List;
import king.model.Card;
import king.model.Suit;
import king.model.Trick;
import king.rules.Contract;

/** Одна раздача: руки, текущая взятка и очки за кон. */
public class Deal {
    private final Contract contract;
    private final Suit trump;
    private final List<List<Card>> hands;
    private final List<GameEvent> events;
    private final int[] points = new int[Trick.PLAYERS];
    private Trick trick;
    private int tricksPlayed = 0;
    private int current;

    /**
     * Создаёт раздачу.
     *
     * @param contract правила кона
     * @param trump    козырь или null
     * @param hands    руки четырёх игроков
     * @param leader   кто заходит первым
     * @param events   журнал, в который попадают события
     */
    public Deal(Contract contract, Suit trump, List<List<Card>> hands, int leader, List<GameEvent> events) {
        this.contract = contract;
        this.trump = trump;
        this.hands = hands;
        this.current = leader;
        this.events = events;
        this.trick = new Trick(trump);
    }

    /** Возвращает правила кона. */
    public Contract contract() {
        return contract;
    }

    /** Возвращает козырь или null. */
    public Suit trump() {
        return trump;
    }

    /** Проверяет, что все 8 взяток сыграны. */
    public boolean isFinished() {
        return tricksPlayed == Contract.TRICKS;
    }

    /** Возвращает игрока, чей сейчас ход. */
    public int currentSeat() {
        return current;
    }

    /** Возвращает очки игроков за этот кон. */
    public int[] points() {
        return points.clone();
    }

    /** Возвращает число сыгранных взяток. */
    public int tricksPlayed() {
        return tricksPlayed;
    }

    /** Возвращает карты текущей взятки. */
    public List<Card> table() {
        return trick.cards();
    }

    /**
     * Возвращает копию руки игрока.
     *
     * @param seat игрок
     * @return карты в руке
     */
    public List<Card> hand(int seat) {
        return new ArrayList<>(hands.get(seat));
    }

    /**
     * Возвращает карты, которыми игрок может сходить сейчас. Нужно отвечать в масть захода;
     * если масти нет, действуют ограничения кона на сброс; при заходе — ограничения на первый ход.
     *
     * @param seat игрок
     * @return допустимые карты, пустой список если сейчас не его ход
     */
    public List<Card> legalMoves(int seat) {
        if (isFinished() || seat != current) {
            return List.of();
        }
        List<Card> hand = hands.get(seat);
        if (trick.isEmpty()) {
            return contract.legalLeads(hand);
        }
        Suit led = trick.ledSuit();
        List<Card> sameSuit = hand.stream().filter(c -> c.suit() == led).toList();
        return sameSuit.isEmpty() ? contract.legalDiscards(hand) : sameSuit;
    }

    /**
     * Делает ход. Если взятка закончилась, определяет, кто её взял, и начисляет очки.
     *
     * @param seat игрок
     * @param card карта
     * @throws IllegalMoveException если ход недопустим
     */
    public void play(int seat, Card card) {
        if (isFinished()) {
            throw new IllegalMoveException("Раздача уже закончена");
        }
        if (seat != current) {
            throw new IllegalMoveException("Сейчас ходит игрок " + current + ", а не " + seat);
        }
        if (!hands.get(seat).contains(card)) {
            throw new IllegalMoveException("У игрока " + seat + " нет карты " + card);
        }
        if (!legalMoves(seat).contains(card)) {
            throw new IllegalMoveException("Карта " + card + " запрещена правилами кона «" + contract.title() + "»");
        }
        hands.get(seat).remove(card);
        trick.add(seat, card);
        events.add(new GameEvent(GameEvent.Type.CARD, "игрок " + seat + ": " + card));
        if (!trick.isComplete()) {
            current = (seat + 1) % Trick.PLAYERS;
            return;
        }
        int winner = trick.winner();
        int gained = contract.points(trick, tricksPlayed);
        points[winner] += gained;
        tricksPlayed++;
        events.add(new GameEvent(GameEvent.Type.TRICK, "взятка " + tricksPlayed + ": " + trick.cards()
                + " -> берёт игрок " + winner + " (" + gained + ")"));
        current = winner;
        trick = new Trick(trump);
    }
}
