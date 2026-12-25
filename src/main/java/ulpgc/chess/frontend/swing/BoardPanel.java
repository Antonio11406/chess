package ulpgc.chess.frontend.swing;

import ulpgc.chess.backend.domain.Board;
import ulpgc.chess.backend.domain.Move;
import ulpgc.chess.backend.domain.PieceType;
import ulpgc.chess.backend.domain.Square;
import ulpgc.chess.frontend.ports.SquareClickListener;

import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.Set;

public class BoardPanel extends JPanel {

    private static final Color LIGHT_SQUARE = new Color(238, 238, 210);
    private static final Color DARK_SQUARE = new Color(118, 150, 86);
    private static final Color SELECTED_SQUARE = new Color(246, 246, 105);
    private static final Color LAST_MOVE_LIGHT = new Color(245, 246, 130);
    private static final Color LAST_MOVE_DARK = new Color(185, 202, 67);
    private static final Color CHECK_COLOR = new Color(225, 75, 75);
    private static final Color AVAILABLE_MOVE_COLOR = new Color(0, 0, 0, 65);
    private final JButton[][] buttons = new JButton[8][8];
    private final boolean blackPerspective;
    private SquareClickListener listener;
    private Move lastMove;
    private Set<Square> legalMoves = new HashSet<>();
    private Square checkedKing;
    private Board currentBoard;
    private Square selectedSquare;

    public BoardPanel(boolean blackPerspective) {
        this.blackPerspective = blackPerspective;

        setLayout(new GridLayout(8, 8));

        initializeBoard();
    }

    private void initializeBoard() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                int x = blackPerspective ? row : 7 - row;
                int y = blackPerspective ? 7 - col : col;

                Square square = new Square(x, y);

                JButton button = createButton(square, row, col);

                buttons[x][y] = button;

                add(button);
            }
        }
    }

    private JButton createButton(Square square,
                                 int row, int col) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                drawCoordinates(
                        g, square, row, col,
                        getWidth(), getHeight()
                );
                drawLegalMoves(
                        g, square,
                        getWidth(), getHeight()
                );
            }
        };

        button.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 48)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setMargin(new Insets(0, 0, 0, 0));

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setBackground(getSquareColor(square));

        button.addActionListener(e -> {
            if (listener != null) {
                listener.onSquareClicked(square);
            }
        });
        return button;
    }

    private void drawCoordinates(Graphics g, Square square,
                                 int row, int col,
                                 int width, int height) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setFont(new Font("SansSerif", Font.BOLD, 13));

        g2.setColor(isLightSquare(square)
                ? DARK_SQUARE
                : LIGHT_SQUARE);

        if (col == 0) {
            String number = String.valueOf(square.x() + 1);

            g2.drawString(number, 4, 15);
        }

        if (row == 7) {
            String letter = String.valueOf(
                    (char) ('a' + square.y())
            );

            g2.drawString(letter, width - 13, height - 5);
        }

        g2.dispose();
    }

    private boolean isLightSquare(Square square) {
        return (square.x() + square.y()) % 2 != 0;
    }

    private Color getSquareColor(Square square) {
        return isLightSquare(square)
                ? LIGHT_SQUARE
                : DARK_SQUARE;
    }

    private boolean isLastMove(Square square) {
        return lastMove != null &&
                (square.equals(lastMove.from()) ||
                        square.equals(lastMove.to()));
    }

    private Color getBackgroundColor(Square square,
                                     Square selected) {

        if (square.equals(checkedKing)) {
            return CHECK_COLOR;
        }
        if (square.equals(selected)) {
            return SELECTED_SQUARE;
        }
        if (isLastMove(square)) {
            return isLightSquare(square)
                    ? LAST_MOVE_LIGHT
                    : LAST_MOVE_DARK;
        }
        return getSquareColor(square);
    }

    public void render(Board board, Square selected) {
        this.selectedSquare = selected;
        this.currentBoard = board;
        checkedKing = board.getCheckedKing();

        if (selected != null) {
            legalMoves = board.getLegalMoves(selected);
        } else {
            legalMoves = Set.of();
        }

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Square square = new Square(row, col);
                JButton button = buttons[row][col];
                button.setBackground(
                        getBackgroundColor(square, selected)
                );

                button.setText(
                        PieceSymbol.toUnicode(
                                board.getPieces().get(square)
                        )
                );
            }
        }
        repaint();
    }

    public void setLastMove(Move lastMove) {
        this.lastMove = lastMove;
    }

    public void setSquareClickListener(
            SquareClickListener listener) {

        this.listener = listener;
    }

    private void drawLegalMoves(Graphics g, Square square,
                                int width, int height) {
        if (!legalMoves.contains(square)) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );
        g2.setColor(AVAILABLE_MOVE_COLOR);
        boolean occupied = currentBoard.getPieces().containsKey(square);
        boolean enPassant =
                square.equals(currentBoard.getEnPassantTarget())
                        && selectedSquare != null
                        && currentBoard.getPieces().get(selectedSquare).type()
                        == PieceType.PAWN;
        int size = Math.min(width, height);
        if (occupied || enPassant) {
            int diameter = size - 12;
            g2.setStroke(new BasicStroke(5));
            g2.drawOval(
                    (width - diameter) / 2,
                    (height - diameter) / 2,
                    diameter,
                    diameter
            );
        } else {
            int diameter = size / 4;
            g2.fillOval(
                    (width - diameter) / 2,
                    (height - diameter) / 2,
                    diameter,
                    diameter
            );
        }
        g2.dispose();
    }
}