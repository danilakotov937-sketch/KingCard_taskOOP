package king.bot;

import java.util.List;
import java.util.Random;
import king.game.Deal;
import king.model.Card;

/** Бот, который ходит случайной допустимой картой. */
public class RandomBot implements Bot {

    @Override
    public String name() {
        return "случайный";
    }

    @Override
    public Card choose(Deal deal, List<Card> legal, Random rng) {
        return legal.get(rng.nextInt(legal.size()));
    }
}
