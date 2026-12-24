public class Bishop extends SlidingPiece {
    public Bishop(Side side) { super(side); }

    @Override public PieceType type() { return PieceType.BISHOP; }

    @Override protected int[][] directions() { return Hex.VERTEX_DIRS; }
}
