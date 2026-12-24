import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Клетка шестиугольной доски (неизменяемый объект, все 91 клетка создаются один раз).
 * Центр доски f6 = (0,0). x — вертикаль относительно f, z растёт "вверх".
 * Клетка существует, если |x|, |z|, |x+z| <= 5.
 */
public final class Hex {
    public static final int R = 5;

    /** Направления через рёбра (ходы ладьи). */
    public static final int[][] EDGE_DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, -1}, {-1, 1}};
    /** Направления через вершины (ходы слона). */
    public static final int[][] VERTEX_DIRS = {{1, 1}, {-1, -1}, {2, -1}, {-2, 1}, {1, -2}, {-1, 2}};
    /** Все 12 направлений (ферзь, король). */
    public static final int[][] ALL_DIRS = concat(EDGE_DIRS, VERTEX_DIRS);
    /** Прыжки коня. */
    public static final int[][] KNIGHT_JUMPS = {
            {1, 2}, {1, -3}, {2, 1}, {2, -3}, {-3, 1}, {-3, 2},
            {-1, -2}, {-1, 3}, {-2, -1}, {-2, 3}, {3, -1}, {3, -2}};

    private static final String FILES = "abcdefghikl";
    private static final Hex[][] CELLS = new Hex[2 * R + 1][2 * R + 1];
    private static final List<Hex> ALL = new ArrayList<>();
    private static final List<Hex> ALL_VIEW = Collections.unmodifiableList(ALL);

    static {
        for (int x = -R; x <= R; x++) {
            for (int z = minZ(x); z <= maxZ(x); z++) {
                Hex h = new Hex(x, z);
                CELLS[x + R][z + R] = h;
                ALL.add(h);
            }
        }
    }

    private final int x;
    private final int z;

    private Hex(int x, int z) {
        this.x = x;
        this.z = z;
    }

    private static int[][] concat(int[][] a, int[][] b) {
        int[][] r = new int[a.length + b.length][];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }

    public static boolean isValid(int x, int z) {
        return x >= -R && x <= R && z >= -R && z <= R && x + z >= -R && x + z <= R;
    }

    /** Клетка по координатам или null, если такой клетки нет. */
    public static Hex at(int x, int z) {
        return isValid(x, z) ? CELLS[x + R][z + R] : null;
    }

    /** Клетка по номеру вертикали (0 = a ... 10 = l) и номеру поля (с 1). */
    public static Hex of(int fileIndex, int rank) {
        int x = fileIndex - R;
        return at(x, minZ(x) + rank - 1);
    }

    public static List<Hex> all() { return ALL_VIEW; }

    public static int minZ(int x) { return Math.max(-R, -R - x); }

    public static int maxZ(int x) { return Math.min(R, R - x); }

    public int x() { return x; }

    public int z() { return z; }

    /** Соседняя клетка по смещению или null за краем доски. */
    public Hex plus(int dx, int dz) { return at(x + dx, z + dz); }

    public int rank() { return z - minZ(x) + 1; }

    public String name() { return FILES.charAt(x + R) + "" + rank(); }

    public int distanceFromCenter() {
        return Math.max(Math.abs(x), Math.max(Math.abs(z), Math.abs(x + z)));
    }

    /** Индекс цвета клетки 0..2 (три цвета доски). */
    public int colorIndex() { return (((x - z) % 3) + 3) % 3; }

    @Override
    public String toString() { return name(); }
}