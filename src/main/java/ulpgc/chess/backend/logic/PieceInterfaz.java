package ulpgc.chess.backend.logic;

import ulpgc.chess.backend.domain.Color;
import ulpgc.chess.backend.domain.PieceType;

public interface PieceInterfaz {
    PieceType type();
    Color color();
}
