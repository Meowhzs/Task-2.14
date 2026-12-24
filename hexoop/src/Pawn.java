import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Пешка: ход вперёд, двойной ход со стартовой клетки, взятие, взятие на проходе, превращение. */
public class Pawn extends Piece {
    private static final PieceType[] PROMOTIONS = {
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT};
    private static final int[][] CAPTURES_WHITE = {{1, 0}, {-1, 1}};
    private static final int[][] CAPTURES_BLACK = {{-1, 0}, {1, -1}};
    private static final Set<Hex> START_WHITE = new HashSet<>();
    private static final Set<Hex> START_BLACK = new HashSet<>();

    static {
        for (int file = 1; file <= 9; file++) {
            START_WHITE.add(Hex.of(file, file <= 5 ? file : 10 - file));
            START_BLACK.add(Hex.of(file, 7));
        }
    }

    public Pawn(Side side) { super(side); }

    @Override public PieceType type() { return PieceType.PAWN; }

    private int[][] captureDirs() { return side == Side.WHITE ? CAPTURES_WHITE : CAPTURES_BLACK; }

    private Set<Hex> startCells() { return side == Side.WHITE ? START_WHITE : START_BLACK; }

    private boolean isLastCell(Hex h) {
        return side == Side.WHITE ? h.z() == Hex.maxZ(h.x()) : h.z() == Hex.minZ(h.x());
    }

    private void addAdvance(Hex from, Hex to, List<Move> out) {
        if (isLastCell(to)) {
            for (PieceType t : PROMOTIONS) out.add(Move.promotion(from, to, t));
        } else {
            out.add(Move.simple(from, to));
        }
    }

    @Override
    public void addMoves(Board board, Hex from, List<Move> out) {
        int f = side.forward();
        Hex one = from.plus(0, f);
        if (one != null && board.get(one) == null) {
            addAdvance(from, one, out);
            Hex two = one.plus(0, f);
            if (two != null && board.get(two) == null && startCells().contains(from)) {
                out.add(Move.doublePush(from, two));
            }
        }
        for (int[] c : captureDirs()) {
            Hex to = from.plus(c[0], c[1]);
            if (to == null) continue;
            Piece other = board.get(to);
            if (other != null) {
                if (other.side() != side) addAdvance(from, to, out);
            } else if (to == board.enPassantTarget()) {
                out.add(Move.enPassant(from, to));
            }
        }
    }

    @Override
    public boolean attacks(Board board, Hex from, Hex target) {
        for (int[] c : captureDirs()) {
            if (from.plus(c[0], c[1]) == target) return true;
        }
        return false;
    }

    @Override
    protected int positional(Hex at) {
        int advance = side == Side.WHITE ? at.z() - Hex.minZ(at.x()) : Hex.maxZ(at.x()) - at.z();
        return super.positional(at) + advance * 6;
    }
}