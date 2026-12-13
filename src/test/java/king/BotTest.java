package king;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import king.bot.RandomBot;
import king.game.Deal;
import king.model.Card;
import king.rules.NoTricksContract;
import org.junit.jupiter.api.Test;

class BotTest {

    @Test
    void randomBotPlaysLegalCard() {
        Deal d = new Deal(new NoTricksContract(), null,
                TestUtil.hands("7S 8H", "9S 9H", "10S 10H", "JS JH"), 0, new ArrayList<>());
        List<Card> legal = d.legalMoves(0);
        Random rng = new Random(1);
        for (int i = 0; i < 20; i++) {
            assertTrue(legal.contains(new RandomBot().choose(d, legal, rng)));
        }
    }
}
