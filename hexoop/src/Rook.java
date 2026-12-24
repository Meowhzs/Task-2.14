/** Ладья: ходит по линиям через рёбра шестиугольников. */
public class Rook extends SlidingPiece {
    public Rook(Side side) { super(side); }

    @Override public PieceType type() { return PieceType.ROOK; }

    @Override protected int[][] directions() { return Hex.EDGE_DIRS; }
}