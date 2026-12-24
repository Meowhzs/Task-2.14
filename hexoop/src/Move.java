/** Ход (неизменяемый объект). Создаётся через фабричные методы. */
public final class Move {
    private final Hex from;
    private final Hex to;
    private final PieceType promotion;
    private final boolean enPassant;
    private final boolean doublePush;

    private Move(Hex from, Hex to, PieceType promotion, boolean enPassant, boolean doublePush) {
        this.from = from;
        this.to = to;
        this.promotion = promotion;
        this.enPassant = enPassant;
        this.doublePush = doublePush;
    }

    public static Move simple(Hex from, Hex to) { return new Move(from, to, null, false, false); }

    public static Move promotion(Hex from, Hex to, PieceType type) { return new Move(from, to, type, false, false); }

    public static Move doublePush(Hex from, Hex to) { return new Move(from, to, null, false, true); }

    public static Move enPassant(Hex from, Hex to) { return new Move(from, to, null, true, false); }

    public Hex from() { return from; }

    public Hex to() { return to; }

    public PieceType promotion() { return promotion; }

    public boolean isEnPassant() { return enPassant; }

    public boolean isDoublePush() { return doublePush; }

    /** Одинаковые ли начало, конец и превращение. */
    public boolean sameAs(Move o) {
        return o != null && from == o.from && to == o.to && promotion == o.promotion;
    }

    @Override
    public String toString() { return from + "-" + to + (promotion != null ? "=" + promotion.shortName() : ""); }
}