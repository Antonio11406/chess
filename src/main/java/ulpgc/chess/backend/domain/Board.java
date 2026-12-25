package ulpgc.chess.backend.domain;

import ulpgc.chess.backend.logic.BoardInitializer;
import ulpgc.chess.backend.logic.MoveValidator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static java.lang.Math.abs;

public class Board implements BoardInitializer {
    private final Map<Square, Piece> pieces;
    private final Color currentTurn;
    private final boolean whiteKingcastling, whiteQueencastling;
    private final boolean blackKingcastling, blackQueencastling;
    private final Square enPassantTarget;
    private final int halfmoveClock, fullmoveNumber;

    public Board() {
        pieces = Map.copyOf(initializaBoard());
        currentTurn = Color.white;
        whiteKingcastling = whiteQueencastling = true;
        blackKingcastling = blackQueencastling = true;
        enPassantTarget = null;
        halfmoveClock = 0;
        fullmoveNumber = 1;
    }

    public Board(Map<Square, Piece> pieces, Color currentTurn, boolean wk, boolean wq,
                 boolean bk, boolean bq, Square enPassantTarget) {
        this(pieces, currentTurn, wk, wq, bk, bq, enPassantTarget, 0, 1);
    }

    public Board(Map<Square, Piece> pieces, Color currentTurn, boolean wk, boolean wq,
                 boolean bk, boolean bq, Square enPassantTarget, int halfmoveClock, int fullmoveNumber) {
        this.pieces = Map.copyOf(pieces);
        this.currentTurn = currentTurn;
        this.whiteKingcastling = wk;
        this.whiteQueencastling = wq;
        this.blackKingcastling = bk;
        this.blackQueencastling = bq;
        this.enPassantTarget = enPassantTarget;
        this.halfmoveClock = halfmoveClock;
        this.fullmoveNumber = fullmoveNumber;
    }

    public Board move(Move move) {
        if (move == null || move.from() == null || move.to() == null)
            throw new IllegalArgumentException("Falta el origen o el destino");
        Piece piece = pieces.get(move.from());
        if (piece == null) throw new IllegalArgumentException("No hay pieza en el origen");
        if (piece.color() != currentTurn) throw new IllegalArgumentException("Turno de " + currentTurn);
        Map<Square, Piece> result = simulate(move, piece);
        if (result == null) throw new IllegalArgumentException("Movimiento ilegal o rey en jaque");

        int distance = abs(move.from().x() - move.to().x());
        boolean pawn = piece.type() == PieceType.PAWN;
        Square target = pawn && distance == 2
                ? new Square((move.from().x() + move.to().x()) / 2, move.from().y()) : null;
        int clock = pawn || pieces.containsKey(move.to()) ? 0 : halfmoveClock + 1;
        Color next = opposite(currentTurn);
        Board board = new Board(result, next,
                whiteKingcastling && keepRight(move, 0, 7),
                whiteQueencastling && keepRight(move, 0, 0),
                blackKingcastling && keepRight(move, 7, 7),
                blackQueencastling && keepRight(move, 7, 0),
                target, clock, fullmoveNumber + (currentTurn == Color.black ? 1 : 0));
        if (board.isCheckmate(next))
            throw new CheckmateException("¡Jaque mate! Ganan las " + currentTurn, board);
        return board;
    }

    private boolean keepRight(Move move, int row, int column) {
        Square corner = new Square(row, column);
        return !move.from().equals(new Square(row, 4))
                && !move.from().equals(corner) && !move.to().equals(corner);
    }

    private Map<Square, Piece> simulate(Move move, Piece piece) {
        if (!MoveValidator.isValidMove(move, this, piece, enPassantTarget)) return null;
        Map<Square, Piece> result = new HashMap<>(pieces);
        Square from = move.from(), to = move.to();
        result.remove(from);
        if (piece.type() == PieceType.PAWN) {
            if (from.y() != to.y() && !pieces.containsKey(to))
                result.remove(new Square(from.x(), to.y()));
            if (to.x() == 0 || to.x() == 7) {
                PieceType promotion = move.promotion() == null ? PieceType.QUEEN : move.promotion();
                piece = new Piece(promotion, piece.color());
            }
        }
        if (piece.type() == PieceType.KING && abs(from.y() - to.y()) == 2) {
            boolean shortSide = to.y() == 6;
            Piece rook = result.remove(new Square(from.x(), shortSide ? 7 : 0));
            result.put(new Square(from.x(), shortSide ? 5 : 3), rook);
        }
        result.put(to, piece);
        return isKingInCheck(piece.color(), result) ? null : result;
    }

    private static Color opposite(Color color) {
        return color == Color.white ? Color.black : Color.white;
    }

    private boolean isKingInCheck(Color color, Map<Square, Piece> position) {
        for (var entry : position.entrySet()) {
            Piece piece = entry.getValue();
            if (piece.color() == color && piece.type() == PieceType.KING)
                return MoveValidator.isSquareAttacked(position, entry.getKey(), opposite(color));
        }
        throw new IllegalArgumentException("Falta el rey " + color);
    }

    public boolean isKingInCheck(Color color) {
        return isKingInCheck(color, pieces);
    }

    private boolean hasLegalMove(Color color) {
        for (var entry : pieces.entrySet()) {
            if (entry.getValue().color() != color) continue;
            for (int x = 0; x < 8; x++) {
                for (int y = 0; y < 8; y++) {
                    Move candidate = new Move(entry.getKey(), new Square(x, y));
                    if (simulate(candidate, entry.getValue()) != null) return true;
                }
            }
        }
        return false;
    }

    public boolean isCheckmate(Color color) {
        return isKingInCheck(color) && !hasLegalMove(color);
    }

    public boolean isStalemate() {
        return !isKingInCheck(currentTurn) && !hasLegalMove(currentTurn);
    }

    public Map<Square, Piece> getPieces() { return pieces; }
    public Color getCurrentTurn() { return currentTurn; }
    public boolean isWhiteKingcastling() { return whiteKingcastling; }
    public boolean isWhiteQueencastling() { return whiteQueencastling; }
    public boolean isBlackKingcastling() { return blackKingcastling; }
    public boolean isBlackQueencastling() { return blackQueencastling; }
    public Square getEnPassantTarget() { return enPassantTarget; }
    public int getHalfmoveClock() { return halfmoveClock; }
    public int getFullmoveNumber() { return fullmoveNumber; }

    public Set<Square> getLegalMoves(Square from) {
        Set<Square> legalMoves = new HashSet<>();
        Piece piece = pieces.get(from);
        if (piece == null || piece.color() != currentTurn) {
            return legalMoves;
        }
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Square to = new Square(x, y);
                Move move = new Move(from, to);
                if (simulate(move, piece) != null) {
                    legalMoves.add(to);
                }
            }
        }
        return legalMoves;
    }

    public Square getCheckedKing() {
        if (!isKingInCheck(currentTurn)) {
            return null;
        }
        for (Map.Entry<Square, Piece> entry : pieces.entrySet()) {
            Piece piece = entry.getValue();
            if (piece.type() == PieceType.KING &&
                    piece.color() == currentTurn) {

                return entry.getKey();
            }
        }
        return null;
    }
}