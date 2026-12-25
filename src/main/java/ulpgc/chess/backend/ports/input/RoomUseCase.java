package ulpgc.chess.backend.ports.input;

import ulpgc.chess.backend.domain.PieceType;
import ulpgc.chess.backend.domain.Room;

public interface RoomUseCase {

    Room createRoom(String playerName);
    Room joinRoom(String roomId, String playerName);
    Room getRoom(String roomId);
    Room makeMove(String roomId, String playerId, int fromX, int fromY, int toX, int toY, PieceType promotion);
}
