import java.util.List;

/** Фигура, ходящая на фиксированные смещения: конь, король. */
public abstract class LeapingPiece extends Piece {
    protected LeapingPiece(Side side) { super(side); }

    protected abstract int[][] offsets();

    @Override
    public void addMoves(Board board, Hex from, List<Move> out) {
        for (int[] d : offsets()) {
            Hex to = from.plus(d[0], d[1]);
            if (to == null) continue;
            Piece other = board.get(to);
            if (other == null || other.side() != side) out.add(Move.simple(from, to));
        }
    }

    @Override
    public boolean attacks(Board board, Hex from, Hex target) {
        for (int[] d : offsets()) {
            if (from.plus(d[0], d[1]) == target) return true;
        }
        return false;
    }
}
