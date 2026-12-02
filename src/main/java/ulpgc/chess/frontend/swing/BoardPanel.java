package ulpgc.chess.frontend.swing;

import ulpgc.chess.backend.domain.Board;
import ulpgc.chess.backend.domain.Square;
import ulpgc.chess.frontend.ports.SquareClickListener;

import javax.swing.*;
import java.awt.*;

public class BoardPanel extends JPanel {
    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);
    private static final Color SELECTED_SQUARE = new Color(186, 202, 68);

    private final JButton[][] buttons = new JButton[8][8];
    private SquareClickListener listener;

    public BoardPanel(){
        setLayout(new GridLayout(8,8));
        Font pieceFont = new Font("Segoe UI Symbol", Font.PLAIN, 44);

        for (int row = 7; row >= 0; row--) {
            for (int col = 0; col < 8; col++) {
                JButton btn = new JButton();
                btn.setFont(pieceFont);
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);

                final Square sq = new Square(row, col);
                btn.addActionListener(e -> {
                    if (listener != null) listener.onSquareClicked(sq);
                });

                buttons[row][col] = btn;
                add(btn);
            }
        }
    }
    public void setSquareClickListener(SquareClickListener listener) {
        this.listener = listener;
    }

    public void render(Board board, Square selected) {
        for (int row = 7; row >= 0; row--) {
            for (int col = 0; col < 8; col++) {
                Square sq = new Square(row, col);
                JButton btn = buttons[row][col];

                if (sq.equals(selected)) {
                    btn.setBackground(SELECTED_SQUARE);
                } else {
                    btn.setBackground((row + col) % 2 != 0 ? LIGHT_SQUARE : DARK_SQUARE);
                }
                btn.setText(PieceSymbol.toUnicode(board.getPieces().get(sq)));
            }
        }
    }
}
