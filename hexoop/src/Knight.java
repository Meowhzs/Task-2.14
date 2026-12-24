/** Конь: прыгает на ближайшую клетку, не лежащую на линиях ладьи и слона. */
public class Knight extends LeapingPiece {
    public Knight(Side side) { super(side); }

    @Override public PieceType type() { return PieceType.KNIGHT; }

    @Override protected int[][] offsets() { return Hex.KNIGHT_JUMPS; }
}