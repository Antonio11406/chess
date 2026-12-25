package ulpgc.chess.frontend.application;

import ulpgc.chess.backend.domain.Board;
import ulpgc.chess.backend.domain.CheckmateException;
import ulpgc.chess.backend.domain.Move;
import ulpgc.chess.backend.domain.Square;

import java.util.ArrayList;
import java.util.List;

public class HistoryController {

    private final List<Board> positions = new ArrayList<>();
    private List<Move> moves = List.of();
    private int currentIndex;

    public HistoryController() {
        positions.add(new Board());
        currentIndex = 0;
    }

    public void loadHistory(List<Move> moves) {
        List<Board> newPositions = new ArrayList<>();

        Board board = new Board();

        newPositions.add(board);

        for (Move move : moves) {
            try {
                board = board.move(move);

            } catch (CheckmateException e) {
                board = e.getFinalBoard();
            }

            newPositions.add(board);
        }

        this.moves = List.copyOf(moves);

        positions.clear();
        positions.addAll(newPositions);

        currentIndex = positions.size() - 1;
    }

    public Board previous() {
        if (hasPrevious()) {
            currentIndex--;
        }

        return getCurrentBoard();
    }

    public Board next() {
        if (hasNext()) {
            currentIndex++;
        }

        return getCurrentBoard();
    }

    public Board getCurrentBoard() {
        return positions.get(currentIndex);
    }

    public boolean hasPrevious() {
        return currentIndex > 0;
    }

    public boolean hasNext() {
        return currentIndex < positions.size() - 1;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public List<Move> getMoves() {
        return moves;
    }

    public String formatMove(Move move) {

        String movement = formatSquare(move.from())
                + " → "
                + formatSquare(move.to());

        if (move.promotion() != null) {
            movement += " = " + switch (move.promotion()) {
                case QUEEN -> "Dama";
                case ROOK -> "Torre";
                case BISHOP -> "Alfil";
                case KNIGHT -> "Caballo";
                default -> throw new IllegalArgumentException(
                        "Promoción inválida"
                );
            };
        }

        return movement;
    }

    private String formatSquare(Square square) {
        char column = (char) ('a' + square.y());
        int row = square.x() + 1;

        return "" + column + row;
    }
}