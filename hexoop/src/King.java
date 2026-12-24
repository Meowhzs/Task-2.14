/** Король: ходит на любую из 12 соседних клеток (по ребру или вершине). */
public class King extends LeapingPiece {
    public King(Side side) { super(side); }

    @Override public PieceType type() { return PieceType.KING; }

    @Override protected int[][] offsets() { return Hex.ALL_DIRS; }

    @Override protected int positional(Hex at) { return 0; }
}