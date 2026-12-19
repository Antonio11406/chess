package ulpgc.chess.backend.infrastructure;

import ulpgc.chess.backend.domain.*;
import java.util.HashMap;
import java.util.Map;

public final class FenMapper {
    private FenMapper() {}

    public static String toFen(Board board) {
        StringBuilder text = new StringBuilder();
        for (int x = 7; x >= 0; x--) {
            int empty = 0;
            for (int y = 0; y < 8; y++) {
                Piece piece = board.getPieces().get(new Square(x, y));
                if (piece == null) {
                    empty++;
                    continue;
                }
                if (empty > 0) text.append(empty);
                empty = 0;
                text.append(symbol(piece));
            }
            if (empty > 0) text.append(empty);
            if (x != 0) text.append('/');
        }
        text.append(board.getCurrentTurn() == Color.white ? " w " : " b ");
        String rights = (board.isWhiteKingcastling() ? "K" : "")
                + (board.isWhiteQueencastling() ? "Q" : "")
                + (board.isBlackKingcastling() ? "k" : "")
                + (board.isBlackQueencastling() ? "q" : "");
        text.append(rights.isEmpty() ? "-" : rights).append(' ');
        Square target = board.getEnPassantTarget();
        if (target == null) text.append('-');
        else text.append((char) ('a' + target.y())).append(target.x() + 1);
        return text.append(' ').append(board.getHalfmoveClock())
                .append(' ').append(board.getFullmoveNumber()).toString();
    }

    public static Board fromFen(String fen) {
        if (fen == null) throw new IllegalArgumentException("Falta la posición FEN");
        String[] parts = fen.strip().split("\\s+");
        if (parts.length != 6) throw new IllegalArgumentException("Se esperan seis campos FEN");
        Map<Square, Piece> pieces = readPieces(parts[0]);
        Color turn = switch (parts[1]) {
            case "w" -> Color.white;
            case "b" -> Color.black;
            default -> throw new IllegalArgumentException("Turno FEN incorrecto");
        };
        String rights = parts[2];
        if (!rights.matches("-|K?Q?k?q?")) throw new IllegalArgumentException("Enroques incorrectos");
        Square target = null;
        if (!parts[3].equals("-")) {
            if (!parts[3].matches(turn == Color.white ? "[a-h]6" : "[a-h]3"))
                throw new IllegalArgumentException("Casilla al paso incorrecta");
            target = new Square(parts[3].charAt(1) - '1', parts[3].charAt(0) - 'a');
        }
        if (!parts[4].matches("[0-9]+") || !parts[5].matches("[1-9][0-9]*"))
            throw new IllegalArgumentException("Contadores incorrectos");
        return new Board(pieces, turn, rights.contains("K"), rights.contains("Q"),
                rights.contains("k"), rights.contains("q"), target,
                Integer.parseInt(parts[4]), Integer.parseInt(parts[5]));
    }

    private static Map<Square, Piece> readPieces(String placement) {
        String[] ranks = placement.split("/", -1);
        if (ranks.length != 8) throw new IllegalArgumentException("Se esperan ocho filas");
        Map<Square, Piece> pieces = new HashMap<>();
        int whiteKings = 0, blackKings = 0;
        for (int row = 0; row < 8; row++) {
            int column = 0;
            boolean digit = false;
            for (char c : ranks[row].toCharArray()) {
                if (c >= '1' && c <= '8') {
                    if (digit) throw new IllegalArgumentException("Dígitos consecutivos en FEN");
                    column += c - '0';
                    digit = true;
                } else {
                    digit = false;
                    if (c == 'K') whiteKings++;
                    if (c == 'k') blackKings++;
                    pieces.put(new Square(7 - row, column++), readPiece(c));
                }
            }
            if (column != 8) throw new IllegalArgumentException("Cada fila debe tener ocho casillas");
        }
        if (whiteKings != 1 || blackKings != 1)
            throw new IllegalArgumentException("Debe haber un rey de cada color");
        return pieces;
    }

    private static char symbol(Piece piece) {
        char c = switch (piece.type()) {
            case KING -> 'k';
            case QUEEN -> 'q';
            case ROOK -> 'r';
            case BISHOP -> 'b';
            case KNIGHT -> 'n';
            case PAWN -> 'p';
        };
        return piece.color() == Color.white ? Character.toUpperCase(c) : c;
    }

    private static Piece readPiece(char c) {
        PieceType type = switch (c) {
            case 'K', 'k' -> PieceType.KING;
            case 'Q', 'q' -> PieceType.QUEEN;
            case 'R', 'r' -> PieceType.ROOK;
            case 'B', 'b' -> PieceType.BISHOP;
            case 'N', 'n' -> PieceType.KNIGHT;
            case 'P', 'p' -> PieceType.PAWN;
            default -> throw new IllegalArgumentException("Pieza desconocida en FEN");
        };
        return new Piece(type, Character.isUpperCase(c) ? Color.white : Color.black);
    }
}