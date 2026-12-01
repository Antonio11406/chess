package ulpgc.chess.frontend.ports;

import ulpgc.chess.backend.domain.Square;

public interface SquareClickListener {
    void onSquareClicked(Square square);
}
