/** Человек: ходы вводятся мышью через интерфейс. */
public class HumanPlayer implements Player {
    @Override public String name() { return "Человек"; }

    @Override public boolean isHuman() { return true; }

    @Override public Move chooseMove(Board board) { return null; }
}