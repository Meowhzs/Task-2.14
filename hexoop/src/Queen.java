/** Ферзь: объединяет ходы ладьи и слона. */
public class Queen extends SlidingPiece {
    public Queen(Side side) { super(side); }

    @Override public PieceType type() { return PieceType.QUEEN; }

    @Override protected int[][] directions() { return Hex.ALL_DIRS; }
}