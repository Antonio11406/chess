package ulpgc.chess.frontend.ports;

import ulpgc.chess.frontend.dto.MoveResponse;
import ulpgc.chess.frontend.dto.RoomSession;
import ulpgc.chess.frontend.dto.RoomState;

public interface ChessService {
    RoomSession createRoom(String playerName) throws Exception;
    RoomSession joinRoom(String roomId, String playerName)
            throws Exception;
    RoomState getRoom(String roomId) throws Exception;
    MoveResponse sendMove(String roomId, String playerId,
                          int fromX, int fromY,
                          int toX, int toY) throws Exception;
}
