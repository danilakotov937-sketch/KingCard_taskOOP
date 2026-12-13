package king.rules;

import king.model.Trick;

/** Кон на взятие: есть козырь, +3 за каждую взятку. */
public class TakeTricksContract implements Contract {
    private final int number;

    /**
     * Создаёт кон на взятие.
     *
     * @param number номер кона (1–4), нужен для названия
     */
    public TakeTricksContract(int number) {
        this.number = number;
    }

    @Override
    public String title() {
        return "Брать взятки №" + number;
    }

    @Override
    public boolean isPositive() {
        return true;
    }

    @Override
    public boolean usesTrump() {
        return true;
    }

    @Override
    public int points(Trick trick, int trickIndex) {
        return 3;
    }
}
