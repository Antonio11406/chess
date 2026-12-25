package ulpgc.chess.frontend.ports;

import ulpgc.chess.backend.domain.Board;
import ulpgc.chess.backend.domain.Move;
import ulpgc.chess.backend.domain.PieceType;
import ulpgc.chess.backend.domain.Square;

import java.util.List;

public interface ChessView {

    void render(Board board, Square selectedSquare);

    void showStatus(String message);

    void showError(String message);

    void showGameOver(String message);

    void showHistory(List<String> moves);

    void updateHistoryPosition(int index, int total);

    void showLive();

    void setLastMove(Move move);

    PieceType choosePromotion();
}