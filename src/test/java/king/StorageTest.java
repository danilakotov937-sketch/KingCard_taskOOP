package king;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import king.game.IllegalMoveException;
import king.game.KingGame;
import king.model.Card;
import king.rules.Contract;
import king.sim.Simulation;
import king.storage.GameStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StorageTest {

    @TempDir
    Path dir;

    @Test
    void finishedGameIsRestoredExactly() throws IOException {
        KingGame game = Simulation.play(77, Simulation.defaultBots());
        Path file = dir.resolve("game.json");
        GameStorage.save(game, 77, file);
        KingGame loaded = GameStorage.load(file);
        assertTrue(loaded.isFinished());
        assertEquals(game.events(), loaded.events());
        assertArrayEquals(game.totals(), loaded.totals());
        assertTrue(Files.readString(file).contains("\"seed\": 77"));
    }

    @Test
    void gameInTheMiddleIsRestoredAndCanContinue() throws IOException {
        KingGame game = new KingGame(Simulation.dealRng(5), Contract.standardTen());
        for (int i = 0; i < 123; i++) {
            game.play(game.currentSeat(), game.legalMoves(game.currentSeat()).get(0));
        }
        Path file = dir.resolve("middle.json");
        GameStorage.save(game, 5, file);
        KingGame loaded = GameStorage.load(file);
        assertEquals(game.currentSeat(), loaded.currentSeat());
        assertEquals(game.currentDeal().hand(game.currentSeat()), loaded.currentDeal().hand(loaded.currentSeat()));
        Card next = game.legalMoves(game.currentSeat()).get(0);
        game.play(game.currentSeat(), next);
        loaded.play(loaded.currentSeat(), next);
        assertEquals(game.events(), loaded.events());
    }

    @Test
    void brokenFileAndIllegalMoveAreRejected() throws IOException {
        Path broken = dir.resolve("broken.json");
        Files.writeString(broken, "это не json");
        assertThrows(JsonParseException.class, () -> GameStorage.load(broken));

        Path cheat = dir.resolve("cheat.json"); // одну и ту же карту нельзя сыграть дважды
        Files.writeString(cheat, "{\"seed\":1,\"moves\":[\"7S\",\"7S\"]}");
        assertThrows(IllegalMoveException.class, () -> GameStorage.load(cheat));
    }
}
