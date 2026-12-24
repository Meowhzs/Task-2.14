/** Игрок: человек или компьютер. */
public interface Player {
    String name();

    boolean isHuman();

    /** Выбирает ход на переданной доске (для компьютера; человек выбирает через интерфейс). */
    Move chooseMove(Board board);
}