package king.rules;

import java.util.List;
import king.model.Card;
import king.model.Trick;

/**
 * Кон — набор правил одной раздачи. Всё, что отличает коны друг от друга, спрятано здесь,
 * поэтому раздача и партия не знают, какой именно кон играется.
 */
public interface Contract {
    /** Число взяток в раздаче. */
    int TRICKS = 8;

    /** Возвращает название кона. */
    String title();

    /** Показывает, разыгрывается ли в коне козырь. */
    default boolean usesTrump() {
        return false;
    }

    /**
     * Считает очки игрока, взявшего взятку (штраф — отрицательное число).
     *
     * @param trick      завершённая взятка
     * @param trickIndex номер взятки в раздаче, с нуля
     * @return очки
     */
    int points(Trick trick, int trickIndex);

    /**
     * Возвращает карты, которыми можно зайти (ограничения на первый ход).
     *
     * @param hand рука игрока
     * @return допустимые карты
     */
    default List<Card> legalLeads(List<Card> hand) {
        return hand;
    }

    /**
     * Возвращает карты, которые можно сыграть, если нет масти захода.
     *
     * @param hand рука игрока
     * @return допустимые карты
     */
    default List<Card> legalDiscards(List<Card> hand) {
        return hand;
    }
}
