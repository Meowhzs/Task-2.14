import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Партия: доска, игроки, история ходов, состояние (игра, мат, пат). */
public class Game {
    public enum State { PLAYING, CHECKMATE, STALEMATE }

    private final Board board = new Board();
    private final List<Move> history = new ArrayList<>();
    private final List<String> notation = new ArrayList<>();
    private Player white;
    private Player black;
    private List<Move> legal = new ArrayList<>();
    private State state = State.PLAYING;
    private boolean check;

    public Game(Player white, Player black) {
        this.white = white;
        this.black = black;
        restart();
    }

    public void setPlayers(Player white, Player black) {
        this.white = white;
        this.black = black;
    }

    public void restart() {
        board.reset();
        history.clear();
        notation.clear();
        refresh();
    }

    private void refresh() {
        legal = board.legalMoves();
        check = board.inCheck(board.sideToMove());
        if (legal.isEmpty()) state = check ? State.CHECKMATE : State.STALEMATE;
        else state = State.PLAYING;
    }

    public Board board() { return board; }

    public State state() { return state; }

    public boolean isCheck() { return check; }

    public Side sideToMove() { return board.sideToMove(); }

    public Player currentPlayer() { return sideToMove() == Side.WHITE ? white : black; }

    /** Победитель при мате, иначе null. */
    public Side winner() { return state == State.CHECKMATE ? sideToMove().opposite() : null; }

    public Hex checkedKing() { return check ? board.findKing(sideToMove()) : null; }

    public Move lastMove() { return history.isEmpty() ? null : history.get(history.size() - 1); }

    public List<String> notation() { return Collections.unmodifiableList(notation); }

    public List<Move> legalMoves() { return Collections.unmodifiableList(legal); }

    public List<Move> legalMovesFrom(Hex from) {
        List<Move> res = new ArrayList<>();
        for (Move m : legal) if (m.from() == from) res.add(m);
        return res;
    }

    /** Находит среди легальных ходов тот, что совпадает с переданным. */
    public Move findLegal(Move wanted) {
        for (Move m : legal) if (m.sameAs(wanted)) return m;
        return null;
    }

    /** Выполняет ход, если он легален. */
    public boolean play(Move move) {
        Move m = findLegal(move);
        if (m == null || state != State.PLAYING) return false;
        String text = describe(m);
        board.make(m);
        history.add(m);
        refresh();
        if (check) text += state == State.CHECKMATE ? "#" : "+";
        notation.add(text);
        return true;
    }

    /** Отменяет ход (или два хода, чтобы снова ходил человек). */
    public boolean undoToHumanTurn() {
        if (history.isEmpty()) return false;
        undoOne();
        while (!history.isEmpty() && !currentPlayer().isHuman()) undoOne();
        refresh();
        return true;
    }

    private void undoOne() {
        board.undo();
        history.remove(history.size() - 1);
        notation.remove(notation.size() - 1);
    }

    private String describe(Move m) {
        Piece p = board.get(m.from());
        boolean capture = m.isEnPassant() || board.get(m.to()) != null;
        String s = p.type().shortName() + m.from().name() + (capture ? "x" : "-") + m.to().name();
        if (m.isEnPassant()) s += " э.п.";
        if (m.promotion() != null) s += "=" + m.promotion().shortName();
        return s;
    }
}