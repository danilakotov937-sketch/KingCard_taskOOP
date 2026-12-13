package king.bot;

import java.util.List;
import java.util.Random;
import king.game.Deal;
import king.model.Card;

/** Бот выбирает карту для хода. Сам бот ничего не хранит, а случайные числа получает снаружи. */
public interface Bot {

    /** Возвращает название бота для таблиц статистики. */
    String name();

    /**
     * Выбирает карту.
     *
     * @param deal  текущая раздача (рука, стол, кон, козырь)
     * @param legal допустимые карты
     * @param rng   генератор случайных чисел
     * @return одна из допустимых карт
     */
    Card choose(Deal deal, List<Card> legal, Random rng);
}
