import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Доска: расположение фигур, генерация ходов, шах, выполнение и откат ходов. */
public class Board {
    private static final int SIZE = 2 * Hex.R + 1;

    /** Данные, нужные для отката хода. */
    private static final class Undo {
        final Move move;
        final Piece moved;
        final Piece captured;
        final Hex capturedAt;
        final Hex prevEpTarget;
        final Hex prevEpPawn;

        Undo(Move move, Piece moved, Piece captured, Hex capturedAt, Hex prevEpTarget, Hex prevEpPawn) {
            this.move = move;
            this.moved = moved;
            this.captured = captured;
            this.capturedAt = capturedAt;
            this.prevEpTarget = prevEpTarget;
            this.prevEpPawn = prevEpPawn;
        }
    }

    private final Piece[][] grid = new Piece[SIZE][SIZE];
    private final Deque<Undo> undoStack = new ArrayDeque<>();
    private Side sideToMove = Side.WHITE;
    private Hex epTarget;   // клетка, "перепрыгнутая" пешкой при двойном ходе
    private Hex epPawn;     // клетка самой пешки, которую можно взять на проходе

    public Piece get(Hex h) { return grid[h.x() + Hex.R][h.z() + Hex.R]; }

    private void set(Hex h, Piece p) { grid[h.x() + Hex.R][h.z() + Hex.R] = p; }

    public Side sideToMove() { return sideToMove; }

    public Hex enPassantTarget() { return epTarget; }

    private void place(PieceType type, Side side, int file, int rank) {
        set(Hex.of(file, rank), type.create(side));
    }

    /** Начальная расстановка Глинского. */
    public void reset() {
        for (Piece[] row : grid) java.util.Arrays.fill(row, null);
        undoStack.clear();
        sideToMove = Side.WHITE;
        epTarget = null;
        epPawn = null;

        Side w = Side.WHITE, b = Side.BLACK;
        place(PieceType.ROOK, w, 2, 1);   place(PieceType.ROOK, w, 8, 1);
        place(PieceType.KNIGHT, w, 3, 1); place(PieceType.KNIGHT, w, 7, 1);
        place(PieceType.QUEEN, w, 4, 1);  place(PieceType.KING, w, 6, 1);
        for (int r = 1; r <= 3; r++) place(PieceType.BISHOP, w, 5, r);

        place(PieceType.ROOK, b, 2, 8);   place(PieceType.ROOK, b, 8, 8);
        place(PieceType.KNIGHT, b, 3, 9); place(PieceType.KNIGHT, b, 7, 9);
        place(PieceType.QUEEN, b, 4, 10); place(PieceType.KING, b, 6, 10);
        for (int r = 9; r <= 11; r++) place(PieceType.BISHOP, b, 5, r);

        for (int file = 1; file <= 9; file++) {
            place(PieceType.PAWN, w, file, file <= 5 ? file : 10 - file);
            place(PieceType.PAWN, b, file, 7);
        }
    }

    public Board copy() {
        Board c = new Board();
        for (int i = 0; i < SIZE; i++) c.grid[i] = grid[i].clone();
        c.sideToMove = sideToMove;
        c.epTarget = epTarget;
        c.epPawn = epPawn;
        return c;
    }

    public void make(Move m) {
        Piece moved = get(m.from());
        Hex capturedAt = m.isEnPassant() ? epPawn : m.to();
        Piece captured = get(capturedAt);
        undoStack.push(new Undo(m, moved, captured, capturedAt, epTarget, epPawn));

        set(capturedAt, null);
        set(m.from(), null);
        set(m.to(), m.promotion() != null ? m.promotion().create(moved.side()) : moved);

        epTarget = null;
        epPawn = null;
        if (m.isDoublePush()) {
            epTarget = Hex.at(m.from().x(), (m.from().z() + m.to().z()) / 2);
            epPawn = m.to();
        }
        sideToMove = sideToMove.opposite();
    }

    public void undo() {
        Undo u = undoStack.pop();
        sideToMove = sideToMove.opposite();
        set(u.move.to(), null);
        set(u.move.from(), u.moved);
        if (u.captured != null) set(u.capturedAt, u.captured);
        epTarget = u.prevEpTarget;
        epPawn = u.prevEpPawn;
    }

    public List<Move> pseudoMoves(Side side) {
        List<Move> moves = new ArrayList<>();
        for (Hex h : Hex.all()) {
            Piece p = get(h);
            if (p != null && p.side() == side) p.addMoves(this, h, moves);
        }
        return moves;
    }

    /** Бьёт ли сторона by клетку target. */
    public boolean isAttacked(Hex target, Side by) {
        for (Hex h : Hex.all()) {
            Piece p = get(h);
            if (p != null && p.side() == by && p.attacks(this, h, target)) return true;
        }
        return false;
    }

    public Hex findKing(Side side) {
        for (Hex h : Hex.all()) {
            Piece p = get(h);
            if (p != null && p.side() == side && p.type() == PieceType.KING) return h;
        }
        return null;
    }

    public boolean inCheck(Side side) {
        Hex k = findKing(side);
        return k != null && isAttacked(k, side.opposite());
    }

    /** Все легальные ходы стороны, которая сейчас ходит. */
    public List<Move> legalMoves() {
        Side side = sideToMove;
        Hex king = findKing(side);
        List<Move> result = new ArrayList<>();
        for (Move m : pseudoMoves(side)) {
            boolean kingMove = get(m.from()).type() == PieceType.KING;
            make(m);
            Hex k = kingMove ? m.to() : king;
            if (k != null && !isAttacked(k, side.opposite())) result.add(m);
            undo();
        }
        return result;
    }

    /** Оценка позиции с точки зрения стороны, которая ходит. */
    public int evaluate() {
        int sum = 0;
        for (Hex h : Hex.all()) {
            Piece p = get(h);
            if (p != null) sum += p.side().forward() * p.score(h);
        }
        return sideToMove == Side.WHITE ? sum : -sum;
    }
}
