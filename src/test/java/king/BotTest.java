package king;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import king.bot.Bot;
import king.bot.ContractBot;
import king.bot.RandomBot;
import king.game.Deal;
import king.model.Card;
import king.rules.Contract;
import king.rules.NoHeartsContract;
import king.rules.NoTricksContract;
import king.rules.TakeTricksContract;
import org.junit.jupiter.api.Test;

class BotTest {

    private static Deal deal(Contract c, String h0, String h1, String h2, String h3) {
        return new Deal(c, null, TestUtil.hands(h0, h1, h2, h3), 0, new ArrayList<>());
    }

    /** Ход бота за игрока seat в текущей раздаче. */
    private static Card move(Bot bot, Deal d, int seat) {
        return bot.choose(d, d.legalMoves(seat), new Random(1));
    }

    @Test
    void randomBotPlaysLegalCard() {
        Deal d = deal(new NoTricksContract(), "7S 8H", "9S 9H", "10S 10H", "JS JH");
        List<Card> legal = d.legalMoves(0);
        Random rng = new Random(1);
        for (int i = 0; i < 20; i++) {
            assertTrue(legal.contains(new RandomBot().choose(d, legal, rng)));
        }
    }

    @Test
    void contractBotDucksUnderTableInPenaltyContract() {
        Deal d = deal(new NoTricksContract(), "9S", "8S 7S JS", "10S", "QS");
        d.play(0, Card.parse("9S"));
        assertEquals(Card.parse("8S"), move(new ContractBot(), d, 1));
    }

    @Test
    void contractBotDumpsHeartWhenNoLedSuit() {
        Deal d = deal(new NoHeartsContract(), "9S", "7H AD", "10S", "QS");
        d.play(0, Card.parse("9S"));
        assertEquals(Card.parse("7H"), move(new ContractBot(), d, 1));
    }

    @Test
    void contractBotLeadsStrongestAndTakesWithWeakestWinner() {
        Deal d = deal(new TakeTricksContract(1), "7S AS 9D", "10S KS 7D", "8S", "7C");
        assertEquals(Card.parse("AS"), move(new ContractBot(), d, 0));
        d = deal(new TakeTricksContract(1), "9S", "10S KS 7D", "8S", "7C");
        d.play(0, Card.parse("9S"));
        assertEquals(Card.parse("10S"), move(new ContractBot(), d, 1));
    }
}
