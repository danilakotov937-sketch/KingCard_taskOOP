package king;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import king.game.KingGame;
import king.sim.Simulation;
import org.junit.jupiter.api.Test;

class SimulationTest {

    @Test
    void sameSeedGivesSameGameAndDifferentSeedsDiffer() {
        KingGame a = Simulation.play(2024, Simulation.defaultBots());
        KingGame b = Simulation.play(2024, Simulation.defaultBots());
        KingGame c = Simulation.play(2025, Simulation.defaultBots());
        assertTrue(a.isFinished());
        assertEquals(a.moves(), b.moves());
        assertTrue(!a.moves().equals(c.moves()));
    }
}
