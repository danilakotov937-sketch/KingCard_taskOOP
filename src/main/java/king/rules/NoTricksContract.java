package king.rules;

import king.model.Trick;

/** Кон «не брать взяток»: −2 за каждую взятку. */
public class NoTricksContract implements Contract {
    @Override
    public String title() {
        return "Не брать взяток";
    }

    @Override
    public int points(Trick trick, int trickIndex) {
        return -2;
    }
}
