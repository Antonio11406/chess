package ulpgc.chess.backend.aplication;

import ulpgc.chess.backend.domain.CheckmateException;
import ulpgc.chess.backend.domain.Move;
import ulpgc.chess.backend.domain.Room;
import ulpgc.chess.backend.domain.Square;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RoomService {
    private final Map<String, Room> rooms = new HashMap<>();

    public Room createRoom(String player) {
        String id = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        Room room = new Room(id, player);
        rooms.put(id, room);
        return room;
    }

    public Room joinRoom(String roomId, String player) {
        Room room = getRoom(roomId);
        room.setBlackPlayer(player);
        return room;
    }

    public Room makeMove(String roomId, int fromX, int fromY, int toX, int toY) {
        Room room = getRoom(roomId);
        Move move = new Move(new Square(fromX, fromY), new Square(toX, toY));
        try {
            room.setBoard(room.getBoard().move(move));
        } catch (CheckmateException e) {
            room.setBoard(e.getFinalBoard());
            throw e;
        }
        return room;
    }

    public Room getRoom(String roomId) {
        if (! rooms.containsKey(roomId)) {
            throw IllegalArgumentException("no existe ninguna sala con ese id")
        }
        return rooms.get(roomId);
    }
}