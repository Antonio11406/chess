package ulpgc.chess.frontend.dto;

import ulpgc.chess.backend.domain.Move;

public record RoomState(String roomId,
                        String whitePlayer,
                        String blackPlayer,
                        String status,
                        String fen,
                        String turn,
                        String createdAt,
                        Move lastMove) {
}
