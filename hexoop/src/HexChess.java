import javax.swing.SwingUtilities;

/**
 * Шестиугольные шахматы Глинского
 **/
public class HexChess {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HexChessFrame().setVisible(true));
    }
}
