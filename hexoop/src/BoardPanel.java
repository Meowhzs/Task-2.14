import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Компонент, рисующий доску и обрабатывающий клики мышью. */
public class BoardPanel extends JPanel {
    private static final Color[] CELL_COLORS = {
            new Color(0xF0D9B5), new Color(0xD9A86C), new Color(0xB5784A)};
    private static final double SQRT3 = Math.sqrt(3);

    private final Game game;
    private final Consumer<Move> onMove;
    private boolean flipped;
    private boolean inputEnabled = true;
    private Hex selected;
    private List<Move> selectedMoves = new ArrayList<>();

    public BoardPanel(Game game, Consumer<Move> onMove) {
        this.game = game;
        this.onMove = onMove;
        setPreferredSize(new Dimension(800, 700));
        setBackground(new Color(0x2B2B2B));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Hex h = hexAt(e.getX(), e.getY());
                if (h != null) handleClick(h);
            }
        });
    }

    public void setFlipped(boolean flipped) { this.flipped = flipped; repaint(); }

    public void setInputEnabled(boolean enabled) { this.inputEnabled = enabled; }

    public void clearSelection() {
        selected = null;
        selectedMoves = new ArrayList<>();
    }

    // ---------- геометрия
    private double cellSize() {
        return Math.min((getWidth() - 20) / 17.0, (getHeight() - 20) / (11 * SQRT3));
    }

    private double centerX(Hex h, double s) {
        return getWidth() / 2.0 + (flipped ? -1 : 1) * s * 1.5 * h.x();
    }

    private double centerY(Hex h, double s) {
        return getHeight() / 2.0 - (flipped ? -1 : 1) * s * SQRT3 * (h.z() + h.x() / 2.0);
    }

    private Path2D hexShape(double cx, double cy, double s) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(60 * i);
            double px = cx + s * Math.cos(a), py = cy + s * Math.sin(a);
            if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
        }
        p.closePath();
        return p;
    }

    private Hex hexAt(int mx, int my) {
        double s = cellSize();
        for (Hex h : Hex.all()) {
            if (hexShape(centerX(h, s), centerY(h, s), s).contains(mx, my)) return h;
        }
        return null;
    }

    // ---------- ввод
    private void handleClick(Hex h) {
        if (!inputEnabled || game.state() != Game.State.PLAYING) return;
        if (selected != null) {
            List<Move> candidates = new ArrayList<>();
            for (Move m : selectedMoves) if (m.to() == h) candidates.add(m);
            if (!candidates.isEmpty()) {
                Move chosen = candidates.get(0);
                if (candidates.size() > 1) {
                    chosen = askPromotion(candidates);
                    if (chosen == null) return;
                }
                clearSelection();
                onMove.accept(chosen);
                return;
            }
        }
        Piece p = game.board().get(h);
        if (p != null && p.side() == game.sideToMove()) {
            selected = h;
            selectedMoves = game.legalMovesFrom(h);
        } else {
            clearSelection();
        }
        repaint();
    }

    private Move askPromotion(List<Move> candidates) {
        String[] names = {"Ферзь", "Ладья", "Слон", "Конь"};
        PieceType[] types = {PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT};
        int r = JOptionPane.showOptionDialog(SwingUtilities.getWindowAncestor(this), "Превращение пешки:",
                "Превращение", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
        if (r < 0) return null;
        for (Move m : candidates) if (m.promotion() == types[r]) return m;
        return null;
    }

    // ---------- отрисовка
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        double s = cellSize();
        Board board = game.board();
        Move last = game.lastMove();
        Hex checked = game.checkedKing();
        Font labelFont = new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(8, (int) (s * 0.28)));

        for (Hex h : Hex.all()) {
            double cx = centerX(h, s), cy = centerY(h, s);
            Path2D shape = hexShape(cx, cy, s * 0.98);
            g.setColor(CELL_COLORS[h.colorIndex()]);
            g.fill(shape);
            if (last != null && (h == last.from() || h == last.to())) overlay(g, shape, new Color(255, 235, 59, 110));
            if (h == checked) overlay(g, shape, new Color(220, 20, 20, 150));
            if (h == selected) overlay(g, shape, new Color(60, 180, 75, 150));
            g.setColor(new Color(60, 40, 20));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(shape);
            g.setFont(labelFont);
            g.setColor(new Color(0, 0, 0, 90));
            g.drawString(h.name(), (float) (cx - s * 0.45), (float) (cy + s * 0.72));
        }

        Font pieceFont = new Font("Dialog", Font.PLAIN, (int) (s * 1.35));
        FontRenderContext frc = g.getFontRenderContext();
        for (Hex h : Hex.all()) {
            Piece p = board.get(h);
            if (p == null) continue;
            TextLayout tl = new TextLayout(p.type().glyph(), pieceFont, frc);
            Rectangle2D b = tl.getBounds();
            Shape outline = tl.getOutline(AffineTransform.getTranslateInstance(
                    centerX(h, s) - b.getCenterX(), centerY(h, s) - b.getCenterY()));
            boolean white = p.side() == Side.WHITE;
            g.setColor(white ? Color.WHITE : new Color(0x1A1A1A));
            g.fill(outline);
            g.setColor(white ? new Color(0x222222) : new Color(0xDDDDDD));
            g.setStroke(new BasicStroke(1.3f));
            g.draw(outline);
        }

        if (selected != null) {
            for (Move m : selectedMoves) {
                double cx = centerX(m.to(), s), cy = centerY(m.to(), s);
                if (m.isEnPassant() || board.get(m.to()) != null) {
                    g.setColor(new Color(200, 30, 30, 200));
                    g.setStroke(new BasicStroke(3f));
                    double r = s * 0.62;
                    g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
                } else {
                    g.setColor(new Color(30, 30, 30, 140));
                    double r = s * 0.2;
                    g.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
                }
            }
        }
    }

    private void overlay(Graphics2D g, Shape shape, Color color) {
        g.setColor(color);
        g.fill(shape);
    }
}