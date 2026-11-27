package king.game;

/**
 * Событие партии. Механика только записывает события в журнал, а выводит их консольный слой.
 *
 * @param type тип события
 * @param text описание для журнала
 */
public record GameEvent(Type type, String text) {

    /** Тип события. */
    public enum Type {
        /** Началась раздача. */ DEAL_START,
        /** Сыграна карта. */ CARD,
        /** Взятка закончена. */ TRICK,
        /** Раздача закончена. */ DEAL_END,
        /** Партия закончена. */ GAME_END
    }
}
