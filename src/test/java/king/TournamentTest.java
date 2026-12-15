package king;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import king.sim.Simulation;
import king.sim.Tournament;
import org.junit.jupiter.api.Test;

class TournamentTest {

    @Test
    void parallelTournamentGivesSameResultsAsSequential() {
        Tournament parallel = new Tournament(Simulation.defaultBots(), 100, 42, true);
        Tournament sequential = new Tournament(Simulation.defaultBots(), 100, 42, false);
        for (int i = 0; i < 100; i++) {
            assertArrayEquals(sequential.results().get(i).totals(), parallel.results().get(i).totals());
        }
        assertEquals(sequential.report(), parallel.report());
    }

    @Test
    void contractBotsWinMoreOftenThanRandomBots() {
        Tournament t = new Tournament(Simulation.defaultBots(), 200, 7, true);
        assertTrue(t.winShare(0) + t.winShare(2) > t.winShare(1) + t.winShare(3));
    }
}
