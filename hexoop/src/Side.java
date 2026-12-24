/** Сторона (цвет игрока). */
public enum Side {
    WHITE("белые", "белых", +1),
    BLACK("чёрные", "чёрных", -1);

    private final String nominative;
    private final String genitive;
    private final int forward;

    Side(String nominative, String genitive, int forward) {
        this.nominative = nominative;
        this.genitive = genitive;
        this.forward = forward;
    }

    public Side opposite() { return this == WHITE ? BLACK : WHITE; }

    /** Направление движения пешек по оси z (+1 вверх, -1 вниз); также знак в оценке позиции. */
    public int forward() { return forward; }

    public String nominative() { return nominative; }

    public String genitive() { return genitive; }
}