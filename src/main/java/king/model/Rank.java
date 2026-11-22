package king.model;

/** Достоинство карты в колоде из 32 карт, от младшей к старшей. */
public enum Rank {
    /** Семёрка. */ SEVEN("7"),
    /** Восьмёрка. */ EIGHT("8"),
    /** Девятка. */ NINE("9"),
    /** Десятка. */ TEN("10"),
    /** Валет. */ JACK("J"),
    /** Дама. */ QUEEN("Q"),
    /** Король. */ KING("K"),
    /** Туз. */ ACE("A");

    private final String label;

    Rank(String label) {
        this.label = label;
    }

    /** Возвращает короткое обозначение (7, 10, J, Q, K, A). */
    public String label() {
        return label;
    }
}
