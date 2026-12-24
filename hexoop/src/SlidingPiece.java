import java.util.List;

/** Дальнобойная фигура: ладья, слон, ферзь. */
public abstract class SlidingPiece extends Piece {
    protected SlidingPiece(Side side) { super(side); }

    protected abstract int[][] directions();

    @Override
    public void addMoves(Board board, Hex from, List<Move> out) {
        for (int[] d : directions()) {
            Hex h = from.plus(d[0], d[1]);
            while (h != null) {
                Piece other = board.get(h);
                if (other == null) {
                    out.add(Move.simple(from, h));
                } else {
                    if (other.side() != side) out.add(Move.simple(from, h));
                    break;
                }
                h = h.plus(d[0], d[1]);
            }
        }
    }

    @Override
    public boolean attacks(Board board, Hex from, Hex target) {
        for (int[] d : directions()) {
            Hex h = from.plus(d[0], d[1]);
            while (h != null) {
                if (h == target) return true;
                if (board.get(h) != null) break;
                h = h.plus(d[0], d[1]);
            }
        }
        return false;
    }
}