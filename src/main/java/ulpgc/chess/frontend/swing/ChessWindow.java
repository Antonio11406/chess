package ulpgc.chess.frontend.swing;

import ulpgc.chess.backend.domain.Board;
import ulpgc.chess.backend.domain.Move;
import ulpgc.chess.backend.domain.PieceType;
import ulpgc.chess.backend.domain.Square;
import ulpgc.chess.frontend.ports.ChessView;
import ulpgc.chess.frontend.ports.SquareClickListener;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChessWindow extends JFrame implements ChessView {

    private final BoardPanel boardPanel;

    private final JLabel statusLabel =
            new JLabel("Turno de las Blancas", SwingConstants.CENTER);

    private final HistoryPanel historyPanel = new HistoryPanel();

    public ChessWindow(String playerColor) {

        boolean blackPerspective =
                playerColor.equalsIgnoreCase("black");

        boardPanel = new BoardPanel(blackPerspective);

        setTitle("Cono Chess");
        setSize(840, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        statusLabel.setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );

        statusLabel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        add(statusLabel, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(historyPanel, BorderLayout.EAST);

        setLocationRelativeTo(null);
    }


    public void setSquareClickListener(
            SquareClickListener listener) {
        boardPanel.setSquareClickListener(listener);
    }

    @Override
    public void render(Board board, Square selectedSquare) {
        boardPanel.render(board, selectedSquare);
    }

    @Override
    public void showStatus(String message) {
        statusLabel.setText(message);
    }

    @Override
    public void showError(String message) {
        statusLabel.setText("❌ " + message);
    }

    @Override
    public void showGameOver(String message) {
        statusLabel.setText(message);

        JOptionPane.showMessageDialog(
                this,
                message,
                "Fin de la partida",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    @Override
    public void showHistory(List<String> moves) {
        historyPanel.setMoves(moves);
    }

    @Override
    public void updateHistoryPosition(int index, int total) {
        historyPanel.updatePosition(index, total);
    }

    @Override
    public void showLive() {
        historyPanel.showLive();
    }

    @Override
    public void setLastMove(Move move) {
        boardPanel.setLastMove(move);
    }

    @Override
    public PieceType choosePromotion() {
        String[] options = {
                "Dama", "Torre", "Alfil", "Caballo"
        };
        int option = JOptionPane.showOptionDialog(
                this,
                "Elige la pieza para coronar",
                "Coronación del peón",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
        return switch (option) {
            case 0 -> PieceType.QUEEN;
            case 1 -> PieceType.ROOK;
            case 2 -> PieceType.BISHOP;
            case 3 -> PieceType.KNIGHT;
            default -> null;
        };
    }

    public void setHistoryListeners(
            Runnable history,
            Runnable previous,
            Runnable next,
            Runnable live) {

        historyPanel.setHistoryListener(history);
        historyPanel.setPreviousListener(previous);
        historyPanel.setNextListener(next);
        historyPanel.setLiveListener(live);
    }
}