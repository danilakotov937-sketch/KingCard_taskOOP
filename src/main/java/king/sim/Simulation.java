package king.sim;

import java.util.List;
import java.util.Random;
import king.bot.Bot;
import king.bot.ContractBot;
import king.bot.RandomBot;
import king.game.KingGame;
import king.model.Card;
import king.rules.Contract;

/**
 * Прогон одной партии ботами. Из зерна партии получаются два разных генератора: один тасует колоду,
 * другой нужен случайным ботам. Колода не зависит от ходов ботов, поэтому партию можно повторить по журналу ходов.
 */
public final class Simulation {

    private Simulation() {
    }

    /** Возвращает состав игроков: боты «по кону» на местах 0 и 2, случайные на местах 1 и 3. */
    public static List<Bot> defaultBots() {
        return List.of(new ContractBot(), new RandomBot(), new ContractBot(), new RandomBot());
    }

    /**
     * Создаёт генератор для тасовки колоды.
     *
     * @param seed зерно партии
     * @return генератор раздач
     */
    public static Random dealRng(long seed) {
        return new Random(seed);
    }

    /**
     * Создаёт генератор для случайных решений ботов (другой, чем для колоды).
     *
     * @param seed зерно партии
     * @return генератор ботов
     */
    public static Random botRng(long seed) {
        return new Random(~seed);
    }

    /**
     * Играет партию до конца.
     *
     * @param seed зерно партии
     * @param bots боты по местам за столом
     * @return оконченная партия
     */
    public static KingGame play(long seed, List<Bot> bots) {
        KingGame game = new KingGame(dealRng(seed), Contract.standardTen());
        Random botRng = botRng(seed);
        while (!game.isFinished()) {
            int seat = game.currentSeat();
            Card card = bots.get(seat).choose(game.currentDeal(), game.legalMoves(seat), botRng);
            game.play(seat, card);
        }
        return game;
    }
}
