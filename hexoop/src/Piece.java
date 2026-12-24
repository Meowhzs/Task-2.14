import java.util.List;

/** Базовый класс шахматной фигуры (неизменяемый: одну фигуру можно использовать на разных досках). */
public abstract class Piece {
    protected final Side side;

    protected Piece(Side side) { this.side = side; }

    public Side side() { return side; }

    public abstract PieceType type();

    /** Добавляет в список все псевдолегальные ходы фигуры из клетки from. */
    public abstract void addMoves(Board board, Hex from, List<Move> out);

    /** Бьёт ли фигура, стоящая на from, клетку target. */
    public abstract boolean attacks(Board board, Hex from, Hex target);

    /** Позиционная надбавка к оценке. */
    protected int positional(Hex at) { return (Hex.R - at.distanceFromCenter()) * 3; }

    /** Оценка фигуры на клетке (материал + позиция). */
    public final int score(Hex at) { return type().value() + positional(at); }
}