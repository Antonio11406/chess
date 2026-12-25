package ulpgc.chess.frontend.ports;

import ulpgc.chess.backend.domain.Move;
import ulpgc.chess.backend.domain.PieceType;
import ulpgc.chess.frontend.dto.MoveResponse;
import ulpgc.chess.frontend.dto.RoomSession;
import ulpgc.chess.frontend.dto.RoomState;

import java.util.List;

public interface ChessService {
    RoomSession createRoom(String playerName) throws Exception;
    RoomSession joinRoom(String roomId, String playerName)
            throws Exception;
    RoomState getRoom(String roomId) throws Exception;
    MoveResponse sendMove(String roomId, String playerId,
                          int fromX, int fromY,
                          int toX, int toY, PieceType promotion) throws Exception;
    List<Move> getHistory(String roomId)
            throws Exception;
}
