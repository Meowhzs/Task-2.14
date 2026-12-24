import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Компьютер: перебор negamax с альфа-бета отсечением. */
public class ComputerPlayer implements Player {
    private static final int MATE = 100000;

    private final Random rnd = new Random();
    private volatile int depth;

    public ComputerPlayer(int depth) { this.depth = depth; }

    public void setDepth(int depth) { this.depth = depth; }

    @Override public String name() { return "Компьютер"; }

    @Override public boolean isHuman() { return false; }

    @Override
    public Move chooseMove(Board board) {
        List<Move> moves = board.legalMoves();
        if (moves.isEmpty()) return null;
        sort(board, moves);
        int d = depth;
        Move best = null;
        int alpha = -2 * MATE;
        for (Move m : moves) {
            board.make(m);
            int score = -negamax(board, d - 1, -2 * MATE, -alpha, 1) + rnd.nextInt(4);
            board.undo();
            if (best == null || score > alpha) {
                alpha = Math.max(alpha, score);
                best = m;
            }
        }
        return best;
    }

    private int negamax(Board board, int d, int alpha, int beta, int ply) {
        if (d == 0) return board.evaluate();
        List<Move> moves = board.legalMoves();
        if (moves.isEmpty()) {
            return board.inCheck(board.sideToMove()) ? -MATE + ply : 0;
        }
        sort(board, moves);
        for (Move m : moves) {
            board.make(m);
            int score = -negamax(board, d - 1, -beta, -alpha, ply + 1);
            board.undo();
            if (score >= beta) return beta;
            if (score > alpha) alpha = score;
        }
        return alpha;
    }

    /** Сначала взятия и превращения. */
    private void sort(Board board, List<Move> moves) {
        moves.sort(Comparator.comparingInt((Move m) -> -orderScore(board, m)));
    }

    private int orderScore(Board board, Move m) {
        int victim = m.isEnPassant() ? PieceType.PAWN.value()
                : board.get(m.to()) != null ? board.get(m.to()).type().value() : 0;
        int attacker = board.get(m.from()).type().value();
        int promo = m.promotion() != null ? m.promotion().value() : 0;
        return victim * 10 - attacker + promo;
    }
}