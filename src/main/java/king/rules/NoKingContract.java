package king.rules;

import java.util.List;
import king.model.Card;

/**
 * Кон «не брать кинга»: −16 за короля червей. Ограничение захода как в коне «не брать червей»;
 * если нет масти захода, кинга нужно сбросить.
 */
public class NoKingContract extends NoHeartsContract {

    /** Создаёт кон «не брать кинга». */
    public NoKingContract() {
        super("Не брать кинга", c -> c.isKingOfHearts() ? -16 : 0);
    }

    @Override
    public List<Card> legalDiscards(List<Card> hand) {
        List<Card> king = hand.stream().filter(Card::isKingOfHearts).toList();
        return king.isEmpty() ? hand : king;
    }
}
