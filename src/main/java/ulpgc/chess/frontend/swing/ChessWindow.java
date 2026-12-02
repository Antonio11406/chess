package ulpgc.chess.frontend.swing;

import ulpgc.chess.backend.domain.Board;
import ulpgc.chess.backend.domain.Square;
import ulpgc.chess.frontend.ports.ChessView;
import ulpgc.chess.frontend.ports.SquareClickListener;

import javax.swing.*;
import java.awt.*;

public class ChessWindow extends JFrame implements ChessView {
    private final BoardPanel boardPanel = new BoardPanel();
    private final JLabel statusLabel = new JLabel("Turno de las Blancas", SwingConstants.CENTER);

    public ChessWindow() {
        setTitle("Cono Chess");
        setSize(640, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(statusLabel, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        setLocationRelativeTo(null);
    }

    public void setSquareClickListener(SquareClickListener listener) {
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
        JOptionPane.showMessageDialog(this, message, "Fin de la partida", JOptionPane.INFORMATION_MESSAGE);
    }
}
