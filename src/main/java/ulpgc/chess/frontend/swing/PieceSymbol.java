package ulpgc.chess.frontend.swing;

import ulpgc.chess.backend.domain.Color;
import ulpgc.chess.backend.domain.Piece;

public class PieceSymbol {
    public static String toUnicode(Piece piece) {
        if (piece == null) return "";
        boolean isWhite = piece.color() == Color.white;
        return switch (piece.type()) {
            case KING -> isWhite ? "♔" : "♚";
            case QUEEN -> isWhite ? "♕" : "♛";
            case ROOK -> isWhite ? "♖" : "♜";
            case BISHOP -> isWhite ? "♗" : "♝";
            case KNIGHT -> isWhite ? "♘" : "♞";
            case PAWN -> isWhite ? "♙" : "♟";
        };
    }
}
