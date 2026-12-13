package king.bot;

import java.util.Comparator;
import java.util.List;
import java.util.Random;
import king.game.Deal;
import king.model.Card;
import king.model.CardOrder;
import king.model.Suit;
import king.model.Trick;
import king.rules.Contract;

/**
 * Бот, который учитывает кон. В штрафных конах он старается не взять взятку и сбросить самые «дорогие» карты,
 * в конах на взятие берёт взятки самой слабой подходящей картой.
 */
public class ContractBot implements Bot {

    @Override
    public String name() {
        return "по кону";
    }

    @Override
    public Card choose(Deal deal, List<Card> legal, Random rng) {
        List<Card> table = deal.table();
        Suit trump = deal.trump();
        if (deal.contract().isPositive()) {
            return chooseToTake(legal, table, trump);
        }
        return chooseToAvoid(deal, legal, table);
    }

    // кон на взятие: заходим самой сильной картой, отвечаем самой слабой из тех, что берут взятку
    private Card chooseToTake(List<Card> legal, List<Card> table, Suit trump) {
        Comparator<Card> strength = Comparator.comparingInt(c -> (c.suit() == trump ? 100 : 0) + c.rank().ordinal());
        if (table.isEmpty()) {
            return legal.stream().max(strength).get();
        }
        List<Card> winning = legal.stream().filter(c -> beatsTable(c, table, trump)).toList();
        return winning.isEmpty() ? legal.stream().min(strength).get() : winning.stream().min(strength).get();
    }

    // штрафной кон: заходим безопасной картой, отвечаем так, чтобы не взять взятку, и сбрасываем опасное
    private Card chooseToAvoid(Deal deal, List<Card> legal, List<Card> table) {
        Comparator<Card> bySafety = Comparator.comparingInt((Card c) -> danger(deal, c)).thenComparing(Card::rank);
        if (table.isEmpty()) {
            return legal.stream().min(bySafety).get();
        }
        List<Card> safe = legal.stream().filter(c -> !beatsTable(c, table, deal.trump())).toList();
        if (safe.isEmpty()) {
            return legal.stream().min(Comparator.comparing(Card::rank)).get(); // взятку не избежать
        }
        return safe.stream().max(bySafety).get();
    }

    // штраф за карту в текущем коне: считаем очки взятки, в которой лежит только эта карта
    private int danger(Deal deal, Card card) {
        Trick trick = new Trick(null);
        trick.add(0, card);
        return -deal.contract().points(trick, deal.tricksPlayed());
    }

    private boolean beatsTable(Card card, List<Card> table, Suit trump) {
        Comparator<Card> order = CardOrder.forTrick(table.get(0).suit(), trump);
        return table.stream().allMatch(t -> order.compare(card, t) > 0);
    }
}
