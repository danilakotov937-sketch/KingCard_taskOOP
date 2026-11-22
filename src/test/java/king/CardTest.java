package king;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import king.model.Card;
import king.model.Rank;
import king.model.Suit;
import org.junit.jupiter.api.Test;

class CardTest {

    @Test
    void parsesKingOfHearts() {
        assertEquals(new Card(Suit.HEARTS, Rank.KING), Card.parse("KH"));
    }

    @Test
    void wrongRecordThrows() {
        assertThrows(IllegalArgumentException.class, () -> Card.parse("ZZ"));
        assertThrows(IllegalArgumentException.class, () -> Card.parse("K"));
    }

    @Test
    void onlyKingOfHeartsIsKing() {
        assertTrue(Card.parse("KH").isKingOfHearts());
        assertFalse(Card.parse("KS").isKingOfHearts());
        assertFalse(Card.parse("QH").isKingOfHearts());
    }
}
