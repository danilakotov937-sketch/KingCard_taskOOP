package king.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import king.game.KingGame;
import king.model.Card;
import king.rules.Contract;
import king.sim.Simulation;

/**
 * Сохранение и загрузка партии в JSON. В файл пишутся зерно и журнал ходов; при загрузке партия создаётся
 * заново с тем же зерном и ходы проигрываются, поэтому позиция восстанавливается точно.
 */
public final class GameStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private GameStorage() {
    }

    /**
     * Содержимое файла сохранения.
     *
     * @param seed  зерно партии
     * @param moves сыгранные карты по порядку в короткой записи, например "KH"
     */
    public record SavedGame(long seed, List<String> moves) {
    }

    /**
     * Сохраняет партию (оконченную или нет) в файл.
     *
     * @param game партия, созданная с генератором {@link Simulation#dealRng(long)}
     * @param seed зерно партии
     * @param file путь к файлу
     * @throws IOException если файл не удалось записать
     */
    public static void save(KingGame game, long seed, Path file) throws IOException {
        List<String> moves = game.moves().stream().map(Card::code).toList();
        Files.writeString(file, GSON.toJson(new SavedGame(seed, moves)));
    }

    /**
     * Загружает партию из файла.
     *
     * @param file путь к файлу
     * @return партия в том же состоянии, в котором её сохранили
     * @throws IOException                          если файл не удалось прочитать
     * @throws com.google.gson.JsonParseException   если файл не похож на JSON сохранения
     * @throws king.game.IllegalMoveException       если в журнале есть недопустимый ход
     */
    public static KingGame load(Path file) throws IOException {
        SavedGame saved = GSON.fromJson(Files.readString(file), SavedGame.class);
        KingGame game = new KingGame(Simulation.dealRng(saved.seed()), Contract.standardTen());
        for (String code : saved.moves()) {
            game.play(game.currentSeat(), Card.parse(code));
        }
        return game;
    }
}
