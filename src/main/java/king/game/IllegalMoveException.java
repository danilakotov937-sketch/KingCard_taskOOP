package king.game;

/** Недопустимый ход: не очередь игрока, нет такой карты или нарушено правило кона. */
public class IllegalMoveException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение.
     *
     * @param message что именно нарушено
     */
    public IllegalMoveException(String message) {
        super(message);
    }
}
