package ulpgc.chess.frontend.dto;

public record RoomState(String roomId, String whitePlayer, String blackPlayer, String status,
                        String fen, String turn, String createdAt) {
}
