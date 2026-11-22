package king.model;

/** Масть карты. Порядок констант задаёт порядок карт в руке. */
public enum Suit {
    /** Пики. */ SPADES("♠"),
    /** Трефы. */ CLUBS("♣"),
    /** Бубны. */ DIAMONDS("♦"),
    /** Червы. */ HEARTS("♥");

    private final String symbol;

    Suit(String symbol) {
        this.symbol = symbol;
    }

    /** Возвращает символ масти для вывода. */
    public String symbol() {
        return symbol;
    }
}
