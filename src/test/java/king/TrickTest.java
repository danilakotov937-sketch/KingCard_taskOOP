package king;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import king.model.Card;
import king.model.CardOrder;
import king.model.Suit;
import king.model.Trick;
import org.junit.jupiter.api.Test;

class TrickTest {

    private static Trick trick(Suit trump, String cards) {
        Trick t = new Trick(trump);
        List<Card> list = TestUtil.cards(cards);
        for (int i = 0; i < list.size(); i++) {
            t.add(i, list.get(i));
        }
        return t;
    }

    @Test
    void trumpBeatsLedSuit() {
        var order = CardOrder.forTrick(Suit.SPADES, Suit.HEARTS);
        assertTrue(order.compare(Card.parse("7H"), Card.parse("AS")) > 0);
    }

    @Test
    void cardOfOtherSuitDoesNotBeatLedSuit() {
        var order = CardOrder.forTrick(Suit.SPADES, null);
        assertTrue(order.compare(Card.parse("AH"), Card.parse("7S")) < 0);
    }

    @Test
    void highestCardOfLedSuitWinsWithoutTrump() {
        assertEquals(2, trick(null, "9S AH KS QS").winner());
    }

    @Test
    void trumpWinsTrick() {
        assertEquals(1, trick(Suit.HEARTS, "AS 7H KS QS").winner());
    }

    @Test
    void highestTrumpWinsAmongTrumps() {
        assertEquals(3, trick(Suit.HEARTS, "AS 7H 9H 10H").winner());
    }

    @Test
    void incompleteTrickHasNoWinner() {
        assertThrows(IllegalStateException.class, () -> trick(null, "7S 8S").winner());
    }
}
