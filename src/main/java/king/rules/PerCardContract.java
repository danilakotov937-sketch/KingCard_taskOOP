package king.rules;

import java.util.function.ToIntFunction;
import king.model.Card;
import king.model.Trick;

/** Кон со штрафом за отдельные карты, которые попали во взятку. */
public class PerCardContract implements Contract {
    private final String title;
    private final ToIntFunction<Card> cost;

    /**
     * Создаёт кон.
     *
     * @param title название
     * @param cost  очки за карту (штраф — отрицательные)
     */
    public PerCardContract(String title, ToIntFunction<Card> cost) {
        this.title = title;
        this.cost = cost;
    }

    @Override
    public String title() {
        return title;
    }

    @Override
    public int points(Trick trick, int trickIndex) {
        return trick.cards().stream().mapToInt(cost).sum();
    }
}
