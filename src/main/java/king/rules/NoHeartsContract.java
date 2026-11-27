package king.rules;

import java.util.List;
import java.util.function.ToIntFunction;
import king.model.Card;
import king.model.Suit;

/**
 * Кон «не брать червей»: −2 за каждую червовую карту.
 * Заходить червой нельзя, пока на руке есть карты другой масти.
 */
public class NoHeartsContract extends PerCardContract {

    /** Создаёт кон «не брать червей». */
    public NoHeartsContract() {
        super("Не брать червей", c -> c.suit() == Suit.HEARTS ? -2 : 0);
    }

    /**
     * Нужен для кона «не брать кинга», у которого то же ограничение захода.
     *
     * @param title название
     * @param cost  очки за карту
     */
    protected NoHeartsContract(String title, ToIntFunction<Card> cost) {
        super(title, cost);
    }

    @Override
    public List<Card> legalLeads(List<Card> hand) {
        List<Card> notHearts = hand.stream().filter(c -> c.suit() != Suit.HEARTS).toList();
        return notHearts.isEmpty() ? hand : notHearts;
    }
}
