package king.model;

import java.util.Comparator;

/** Компараторы карт. */
public final class CardOrder {

    /** Порядок карт в руке: по масти, внутри масти от старшей к младшей. */
    public static final Comparator<Card> HAND =
            Comparator.comparing(Card::suit).thenComparing(Card::rank, Comparator.reverseOrder());

    private CardOrder() {
    }

    /**
     * Сравнивает карты по силе во взятке: козырь сильнее масти захода, масть захода сильнее остальных.
     *
     * @param led   масть первой карты взятки
     * @param trump козырь или null, если козыря нет
     * @return компаратор: чем больше карта, тем она сильнее
     */
    public static Comparator<Card> forTrick(Suit led, Suit trump) {
        return Comparator.comparingInt(c -> power(c, led, trump));
    }

    private static int power(Card c, Suit led, Suit trump) {
        if (c.suit() == trump) {
            return 200 + c.rank().ordinal();
        }
        if (c.suit() == led) {
            return 100 + c.rank().ordinal();
        }
        return 0; // карта чужой масти взятку не берёт
    }
}
