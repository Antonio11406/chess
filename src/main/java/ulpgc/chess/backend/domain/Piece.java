package ulpgc.chess.backend.domain;

import ulpgc.chess.backend.logic.PieceInterfaz;

public record Piece(PieceType type, Color color) implements PieceInterfaz{

}
