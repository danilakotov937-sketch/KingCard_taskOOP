package king;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import king.model.Card;

/** Вспомогательные методы для тестов. */
final class TestUtil {
    private TestUtil() {
    }

    /** Список карт из записи вида "7S AH 10D". */
    static List<Card> cards(String line) {
        return new ArrayList<>(Arrays.stream(line.trim().split("\\s+")).map(Card::parse).toList());
    }

    /** Четыре руки из текстовой записи. */
    static List<List<Card>> hands(String h0, String h1, String h2, String h3) {
        return new ArrayList<>(List.of(cards(h0), cards(h1), cards(h2), cards(h3)));
    }
}
