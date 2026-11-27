package king;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import king.game.Deal;
import king.game.GameEvent;
import king.game.IllegalMoveException;
import king.model.Card;
import king.model.Rank;
import king.model.Suit;
import king.rules.Contract;
import king.rules.NoHeartsContract;
import king.rules.NoKingContract;
import king.rules.NoTricksContract;
import org.junit.jupiter.api.Test;

class DealTest {

    private static Deal deal(Contract c, String h0, String h1, String h2, String h3) {
        return new Deal(c, null, TestUtil.hands(h0, h1, h2, h3), 0, new ArrayList<>());
    }

    @Test
    void mustFollowSuit() {
        Deal d = deal(new NoTricksContract(), "7S AH", "8S 9H", "10S 8D", "JS 8C");
        d.play(0, Card.parse("7S"));
        assertEquals(TestUtil.cards("8S"), d.legalMoves(1));
    }

    @Test
    void cannotIgnoreLedSuit() {
        Deal d = deal(new NoTricksContract(), "7S", "8S 9H", "9S", "10S");
        d.play(0, Card.parse("7S"));
        assertThrows(IllegalMoveException.class, () -> d.play(1, Card.parse("9H")));
    }

    @Test
    void cannotLeadHeartsIfHasOtherSuit() {
        Deal d = deal(new NoHeartsContract(), "7H 8S", "7S", "8D", "9D");
        assertEquals(TestUtil.cards("8S"), d.legalMoves(0));
        assertThrows(IllegalMoveException.class, () -> d.play(0, Card.parse("7H")));
    }

    @Test
    void kingMustBeDiscardedWithoutLedSuit() {
        Deal d = deal(new NoKingContract(), "7S AD", "KH 8D", "9S", "10S");
        d.play(0, Card.parse("7S"));
        assertEquals(TestUtil.cards("KH"), d.legalMoves(1));
    }

    @Test
    void wrongTurnThrows() {
        Deal d = deal(new NoTricksContract(), "7S", "8S", "9S", "10S");
        assertThrows(IllegalMoveException.class, () -> d.play(1, Card.parse("8S")));
    }

    @Test
    void winnerLeadsNextAndGetsPoints() {
        Deal d = deal(new NoTricksContract(), "7S 8S", "9S 7D", "10S 7C", "JS 8C");
        for (String c : new String[] {"7S", "9S", "10S", "JS"}) {
            d.play(d.currentSeat(), Card.parse(c));
        }
        assertEquals(3, d.currentSeat());
        assertArrayEquals(new int[] {0, 0, 0, -2}, d.points());
    }

    @Test
    void fullDealHasEightTricks() {
        // у каждого игрока одна масть: все взятки берёт игрок 0 (только он ходит пиками)
        List<List<Card>> hands = new ArrayList<>();
        for (Suit s : Suit.values()) {
            List<Card> hand = new ArrayList<>();
            for (Rank r : Rank.values()) {
                hand.add(new Card(s, r));
            }
            hands.add(hand);
        }
        List<GameEvent> log = new ArrayList<>();
        Deal d = new Deal(new NoTricksContract(), null, hands, 0, log);
        while (!d.isFinished()) {
            d.play(d.currentSeat(), d.legalMoves(d.currentSeat()).get(0));
        }
        assertEquals(8, d.tricksPlayed());
        assertArrayEquals(new int[] {-16, 0, 0, 0}, d.points());
        assertThrows(IllegalMoveException.class, () -> d.play(0, Card.parse("7S")));
    }
}
