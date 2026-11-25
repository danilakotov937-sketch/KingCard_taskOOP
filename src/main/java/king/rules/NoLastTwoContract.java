package king.rules;

import king.model.Trick;

/** Кон «не брать две последние»: −8 за каждую из двух последних взяток. */
public class NoLastTwoContract implements Contract {
    @Override
    public String title() {
        return "Не брать две последние";
    }

    @Override
    public int points(Trick trick, int trickIndex) {
        return trickIndex >= TRICKS - 2 ? -8 : 0;
    }
}
