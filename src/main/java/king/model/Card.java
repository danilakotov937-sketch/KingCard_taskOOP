package king.model;

/**
 * Игральная карта.
 *
 * @param suit масть
 * @param rank достоинство
 */
public record Card(Suit suit, Rank rank) {

    /**
     * Разбирает запись вида "KH", "10S", "7d": достоинство и первая буква масти.
     *
     * @param text запись карты
     * @return карта
     * @throws IllegalArgumentException если запись неверная
     */
    public static Card parse(String text) {
        String t = text.trim().toUpperCase();
        if (t.length() < 2) {
            throw new IllegalArgumentException("Неверная карта: " + text);
        }
        String rankPart = t.substring(0, t.length() - 1);
        char suitChar = t.charAt(t.length() - 1);
        for (Suit s : Suit.values()) {
            for (Rank r : Rank.values()) {
                if (s.name().charAt(0) == suitChar && r.label().equals(rankPart)) {
                    return new Card(s, r);
                }
            }
        }
        throw new IllegalArgumentException("Неверная карта: " + text);
    }

    /** Возвращает короткую запись карты для файлов, например "KH" или "10S" (обратна к {@link #parse}). */
    public String code() {
        return rank.label() + suit.name().charAt(0);
    }

    /** Проверяет, что это король червей («кинг»). */
    public boolean isKingOfHearts() {
        return suit == Suit.HEARTS && rank == Rank.KING;
    }

    @Override
    public String toString() {
        return rank.label() + suit.symbol();
    }
}
