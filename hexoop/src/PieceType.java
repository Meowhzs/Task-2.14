/** Тип фигуры: обозначение, символ, стоимость и фабрика. */
public enum PieceType {
    PAWN("", "\u265F", 100) {
        public Piece create(Side side) { return new Pawn(side); }
    },
    KNIGHT("К", "\u265E", 300) {
        public Piece create(Side side) { return new Knight(side); }
    },
    BISHOP("С", "\u265D", 330) {
        public Piece create(Side side) { return new Bishop(side); }
    },
    ROOK("Л", "\u265C", 500) {
        public Piece create(Side side) { return new Rook(side); }
    },
    QUEEN("Ф", "\u265B", 950) {
        public Piece create(Side side) { return new Queen(side); }
    },
    KING("Кр", "\u265A", 0) {
        public Piece create(Side side) { return new King(side); }
    };

    private final String shortName;
    private final String glyph;
    private final int value;

    PieceType(String shortName, String glyph, int value) {
        this.shortName = shortName;
        this.glyph = glyph;
        this.value = value;
    }

    public abstract Piece create(Side side);

    public String shortName() { return shortName; }

    public String glyph() { return glyph; }

    public int value() { return value; }
}