package king;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import king.game.GameEvent;
import king.game.IllegalMoveException;
import king.game.KingGame;
import king.model.Card;
import king.rules.Contract;
import org.junit.jupiter.api.Test;

class KingGameTest {

    /** Играет всю партию случайными допустимыми ходами. */
    private static KingGame playFull(long seed) {
        Random rng = new Random(seed);
        KingGame game = new KingGame(rng, Contract.standardTen());
        while (!game.isFinished()) {
            int seat = game.currentSeat();
            List<Card> moves = game.legalMoves(seat);
            game.play(seat, moves.get(rng.nextInt(moves.size())));
        }
        return game;
    }

    private static long count(KingGame game, GameEvent.Type type) {
        return game.events().stream().filter(e -> e.type() == type).count();
    }

    @Test
    void fullGameFromFixedSeed() {
        KingGame game = playFull(12345);
        assertTrue(game.isFinished());
        assertArrayEquals(new int[] {-10, 16, -15, 9}, game.totals());
    }

    @Test
    void sameSeedGivesSameGame() {
        assertEquals(playFull(99).events(), playFull(99).events());
    }

    @Test
    void sumOfPointsIsZero() {
        for (long seed = 0; seed < 30; seed++) {
            assertEquals(0, Arrays.stream(playFull(seed).totals()).sum());
        }
    }

    @Test
    void journalHasAllEvents() {
        KingGame game = playFull(5);
        assertEquals(10, count(game, GameEvent.Type.DEAL_START));
        assertEquals(10, count(game, GameEvent.Type.DEAL_END));
        assertEquals(80, count(game, GameEvent.Type.TRICK));
        assertEquals(320, count(game, GameEvent.Type.CARD));
        assertEquals(1, count(game, GameEvent.Type.GAME_END));
    }

    @Test
    void mechanicsDoNotPrintToConsole() {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            playFull(777);
        } finally {
            System.setOut(original);
        }
        assertEquals(0, buffer.size());
    }

    @Test
    void playOutOfTurnThrows() {
        KingGame game = new KingGame(new Random(1), Contract.standardTen());
        int wrong = (game.currentSeat() + 1) % 4;
        Card card = game.currentDeal().hand(wrong).get(0);
        assertThrows(IllegalMoveException.class, () -> game.play(wrong, card));
    }

    @Test
    void cannotPlayAfterGameEnds() {
        KingGame game = playFull(4);
        assertThrows(IllegalMoveException.class, () -> game.play(0, Card.parse("7S")));
    }

    @Test
    void journalAndDealPointsAreKept() {
        KingGame game = playFull(6);
        assertEquals(320, game.moves().size());
        assertEquals(10, game.dealPoints().size());
        int[] sum = new int[4];
        for (int[] points : game.dealPoints()) {
            for (int i = 0; i < 4; i++) {
                sum[i] += points[i];
            }
        }
        assertArrayEquals(game.totals(), sum);
    }
}
