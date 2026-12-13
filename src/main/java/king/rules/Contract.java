package king.rules;

import java.util.List;
import king.model.Card;
import king.model.Rank;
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

    /** Показывает, нужно ли в коне брать взятки (кон на взятие), а не избегать их. */
    default boolean isPositive() {
        return false;
    }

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

    /**
     * Возвращает десять конов партии в порядке розыгрыша: шесть штрафных и четыре на взятие.
     * Сумма штрафов (−96) равна сумме наград (+96), поэтому сумма очков партии всегда нулевая.
     *
     * @return список конов
     */
    static List<Contract> standardTen() {
        return List.of(
                new NoTricksContract(),
                new NoHeartsContract(),
                new PerCardContract("Не брать дам", c -> c.rank() == Rank.QUEEN ? -4 : 0),
                new PerCardContract("Не брать королей и валетов",
                        c -> c.rank() == Rank.KING || c.rank() == Rank.JACK ? -2 : 0),
                new NoLastTwoContract(),
                new NoKingContract(),
                new TakeTricksContract(1),
                new TakeTricksContract(2),
                new TakeTricksContract(3),
                new TakeTricksContract(4));
    }
}
