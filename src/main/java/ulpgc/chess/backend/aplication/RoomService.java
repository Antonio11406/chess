package ulpgc.chess.backend.aplication;

import ulpgc.chess.backend.domain.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RoomService {

    private final Map<String, Room> rooms = new HashMap<>();

    public Room createRoom(String playerName) {
        String id = generateRoomId();
        Player whitePlayer = createPlayer(playerName);
        Room room = new Room(id, whitePlayer);

        rooms.put(id, room);

        return room;
    }

    public Room joinRoom(String roomId, String playerName) {
        Room room = getRoom(roomId);
        Player blackPlayer = createPlayer(playerName);

        room.join(blackPlayer);

        return room;
    }

    public Room makeMove(String roomId, String playerId,
                         int fromX, int fromY,
                         int toX, int toY) {

        Room room = getRoom(roomId);
        Player player = getPlayer(room, playerId);

        Move move = new Move(
                new Square(fromX, fromY),
                new Square(toX, toY)
        );

        room.makeMove(player, move);

        return room;
    }

    public Room getRoom(String roomId) {
        Room room = rooms.get(roomId);

        if (room == null) {
            throw new IllegalArgumentException(
                    "No existe ninguna sala con ese id"
            );
        }

        return room;
    }

    private Player createPlayer(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre no puede estar vacío"
            );
        }

        return new Player(
                UUID.randomUUID().toString(),
                name.trim()
        );
    }

    private Player getPlayer(Room room, String playerId) {
        if (room.getWhitePlayer().id().equals(playerId)) {
            return room.getWhitePlayer();
        }

        if (room.getBlackPlayer() != null &&
                room.getBlackPlayer().id().equals(playerId)) {
            return room.getBlackPlayer();
        }

        throw new IllegalArgumentException(
                "El jugador no pertenece a la sala"
        );
    }

    private String generateRoomId() {
        String id;

        do {
            id = UUID.randomUUID().toString()
                    .substring(0, 4)
                    .toUpperCase();
        } while (rooms.containsKey(id));

        return id;
    }
}