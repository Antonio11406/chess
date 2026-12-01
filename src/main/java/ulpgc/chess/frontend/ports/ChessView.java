package ulpgc.chess.frontend.ports;

import ulpgc.chess.backend.domain.Board;
import ulpgc.chess.backend.domain.Square;

public interface ChessView {
    void render(Board board, Square selectedSquare);
    void showStatus(String message);
    void showError(String message);
    void showGameOver(String message);
}
