import javax.swing.*;
import java.awt.*;

/** Главное окно: панель управления, доска, список ходов и строка состояния. */
public class HexChessFrame extends JFrame {
    private final Game game = new Game(new HumanPlayer(), new HumanPlayer());
    private final ComputerPlayer computer = new ComputerPlayer(2);
    private final BoardPanel boardPanel = new BoardPanel(game, this::onHumanMove);

    private final JComboBox<String> modeBox = new JComboBox<>(new String[]{
            "Два игрока", "Я — белые, против компьютера", "Я — чёрные, против компьютера"});
    private final JComboBox<String> levelBox = new JComboBox<>(new String[]{"Лёгкий", "Средний", "Сильный"});
    private final JCheckBox flipBox = new JCheckBox("Перевернуть");
    private final JLabel status = new JLabel(" ");
    private final JTextArea log = new JTextArea();

    private boolean thinking;
    private int gameId;

    public HexChessFrame() {
        super("Шестиугольные шахматы Глинского");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton newButton = new JButton("Новая игра");
        JButton undoButton = new JButton("Отменить ход");
        levelBox.setSelectedIndex(1);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(newButton);
        top.add(undoButton);
        top.add(modeBox);
        top.add(levelBox);
        top.add(flipBox);

        log.setEditable(false);
        log.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(log);
        scroll.setPreferredSize(new Dimension(190, 100));

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        status.setFont(status.getFont().deriveFont(Font.BOLD, 14f));

        add(top, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(scroll, BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);

        newButton.addActionListener(e -> newGame());
        undoButton.addActionListener(e -> undo());
        modeBox.addActionListener(e -> newGame());
        levelBox.addActionListener(e -> computer.setDepth(levelBox.getSelectedIndex() + 1));
        flipBox.addActionListener(e -> boardPanel.setFlipped(flipBox.isSelected()));

        pack();
        setLocationRelativeTo(null);
        newGame();
    }

    private void newGame() {
        gameId++;
        thinking = false;
        int mode = modeBox.getSelectedIndex();
        computer.setDepth(levelBox.getSelectedIndex() + 1);
        switch (mode) {
            case 1: game.setPlayers(new HumanPlayer(), computer); break;
            case 2: game.setPlayers(computer, new HumanPlayer()); break;
            default: game.setPlayers(new HumanPlayer(), new HumanPlayer());
        }
        game.restart();
        boardPanel.setFlipped(mode == 2);
        flipBox.setSelected(mode == 2);
        boardPanel.clearSelection();
        sync();
    }

    private void undo() {
        if (thinking) return;
        game.undoToHumanTurn();
        boardPanel.clearSelection();
        sync();
    }

    private void onHumanMove(Move move) {
        if (thinking) return;
        game.play(move);
        sync();
    }

    /** Обновляет интерфейс по состоянию партии и при необходимости запускает компьютер. */
    private void sync() {
        switch (game.state()) {
            case CHECKMATE:
                status.setText("Мат! Победили " + game.winner().nominative() + ".");
                break;
            case STALEMATE:
                status.setText("Пат! По правилам Глинского сторона, поставившая пат, получает ¾ очка.");
                break;
            default:
                status.setText("Ход " + game.sideToMove().genitive() + (game.isCheck() ? " — шах!" : ""));
        }
        rebuildLog();
        boolean playing = game.state() == Game.State.PLAYING;
        boardPanel.setInputEnabled(!thinking && playing && game.currentPlayer().isHuman());
        boardPanel.repaint();
        if (playing && !thinking && !game.currentPlayer().isHuman()) startComputer();
    }

    private void rebuildLog() {
        StringBuilder sb = new StringBuilder();
        java.util.List<String> moves = game.notation();
        for (int i = 0; i < moves.size(); i++) {
            if (i % 2 == 0) sb.append(i / 2 + 1).append(". ");
            sb.append(moves.get(i)).append(i % 2 == 0 ? "  " : "\n");
        }
        log.setText(sb.toString());
        log.setCaretPosition(log.getDocument().getLength());
    }

    private void startComputer() {
        thinking = true;
        status.setText("Компьютер думает…");
        boardPanel.setInputEnabled(false);
        final int id = gameId;
        final Player player = game.currentPlayer();
        final Board copy = game.board().copy();
        new SwingWorker<Move, Void>() {
            @Override
            protected Move doInBackground() { return player.chooseMove(copy); }

            @Override
            protected void done() {
                if (id != gameId) return;
                thinking = false;
                try {
                    Move chosen = get();
                    if (chosen != null) game.play(chosen);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                sync();
            }
        }.execute();
    }
}