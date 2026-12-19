package ulpgc.chess.backend.logic;

import ulpgc.chess.backend.domain.*;
import java.util.Map;
import static java.lang.Math.abs;

public class MoveValidator {

    public static boolean isValidMove(Move move, Board board, Piece piece, Square enPassantTarget) {
        if (move == null || move.from() == null || move.to() == null || piece == null) return false;
        Map<Square, Piece> pieces = board.getPieces();
        if (!piece.equals(pieces.get(move.from())) || move.from().equals(move.to())) return false;
        Piece target = pieces.get(move.to());
        if (target != null && (target.color() == piece.color() || target.type() == PieceType.KING)) return false;
        if (move.promotion() != null && (piece.type() != PieceType.PAWN ||
                move.to().x() != (piece.color() == Color.white ? 7 : 0) ||
                move.promotion() == PieceType.KING || move.promotion() == PieceType.PAWN)) return false;

        if (piece.type() == PieceType.PAWN)
            return validatePawn(move, pieces, piece, enPassantTarget);
        if (piece.type() == PieceType.KING && abs(move.to().y() - move.from().y()) == 2)
            return canCastle(move, board, piece);
        return attacks(move.from(), move.to(), piece, pieces);
    }

    private static boolean validatePawn(Move move, Map<Square, Piece> pieces, Piece piece, Square target) {
        Square from = move.from(), to = move.to();
        int step = piece.color() == Color.white ? 1 : -1;
        int start = piece.color() == Color.white ? 1 : 6;
        int dx = to.x() - from.x();
        if (from.y() == to.y()) {
            if (pieces.containsKey(to)) return false;
            return dx == step || (from.x() == start && dx == 2 * step
                    && !pieces.containsKey(new Square(from.x() + step, from.y())));
        }
        if (dx != step || abs(to.y() - from.y()) != 1) return false;
        if (pieces.containsKey(to)) return true;
        if (!to.equals(target) || from.x() != (step == 1 ? 4 : 3)) return false;
        Piece captured = pieces.get(new Square(from.x(), to.y()));
        return captured != null && captured.type() == PieceType.PAWN && captured.color() != piece.color();
    }

    private static boolean canCastle(Move move, Board board, Piece king) {
        boolean white = king.color() == Color.white;
        int row = white ? 0 : 7;
        if (move.from().x() != row || move.from().y() != 4 || move.to().x() != row) return false;
        boolean shortSide = move.to().y() == 6;
        boolean allowed = white
                ? (shortSide ? board.isWhiteKingcastling() : board.isWhiteQueencastling())
                : (shortSide ? board.isBlackKingcastling() : board.isBlackQueencastling());
        if (!allowed) return false;
        Map<Square, Piece> pieces = board.getPieces();
        Square corner = new Square(row, shortSide ? 7 : 0);
        Piece rook = pieces.get(corner);
        if (rook == null || rook.type() != PieceType.ROOK || rook.color() != king.color()) return false;
        if (isPathBlocked(move.from(), corner, pieces)) return false;
        Color enemy = white ? Color.black : Color.white;
        return !isSquareAttacked(pieces, move.from(), enemy)
                && !isSquareAttacked(pieces, new Square(row, shortSide ? 5 : 3), enemy)
                && !isSquareAttacked(pieces, move.to(), enemy);
    }

    public static boolean isSquareAttacked(Map<Square, Piece> pieces, Square square, Color attacker) {
        for (var entry : pieces.entrySet()) {
            Piece piece = entry.getValue();
            if (piece.color() == attacker && attacks(entry.getKey(), square, piece, pieces)) return true;
        }
        return false;
    }


    private static boolean attacks(Square from, Square to, Piece piece, Map<Square, Piece> pieces) {
        int dx = abs(to.x() - from.x()), dy = abs(to.y() - from.y());
        if (dx == 0 && dy == 0) return false;
        return switch (piece.type()) {
            case KING -> dx <= 1 && dy <= 1;
            case KNIGHT -> (dx == 2 && dy == 1) || (dx == 1 && dy == 2);
            case PAWN -> dy == 1 && to.x() - from.x() == (piece.color() == Color.white ? 1 : -1);
            case BISHOP -> validateBishop(from, to, pieces);
            case ROOK -> validateRook(from, to, pieces);
            case QUEEN -> validateRook(from, to, pieces) || validateBishop(from, to, pieces);
        };
    }

    private static boolean validateBishop(Square from, Square to, Map<Square, Piece> pieces) {
        return abs(from.x() - to.x()) == abs(from.y() - to.y()) && !isPathBlocked(from, to, pieces);
    }

    private static boolean validateRook(Square from, Square to, Map<Square, Piece> pieces) {
        return (from.x() == to.x() || from.y() == to.y()) && !isPathBlocked(from, to, pieces);
    }


    private static boolean isPathBlocked(Square from, Square to, Map<Square, Piece> pieces) {
        int stepX = Integer.compare(to.x(), from.x());
        int stepY = Integer.compare(to.y(), from.y());
        int x = from.x() + stepX, y = from.y() + stepY;
        while (x != to.x() || y != to.y()) {
            if (pieces.containsKey(new Square(x, y))) return true;
            x += stepX;
            y += stepY;
        }
        return false;
    }
}