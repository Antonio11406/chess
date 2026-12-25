package ulpgc.chess.backend.application;
import ulpgc.chess.backend.domain.*;
import ulpgc.chess.backend.ports.input.RoomUseCase;
import ulpgc.chess.backend.ports.output.RoomRepository;

import java.util.UUID;

public class RoomService implements RoomUseCase {

    private final RoomRepository repository;

    public RoomService(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public Room createRoom(String playerName) {
        String id = generateRoomId();
        Player whitePlayer = createPlayer(playerName);
        Room room = new Room(id, whitePlayer);

        repository.save(room);

        return room;
    }

    @Override
    public Room joinRoom(String roomId, String playerName) {
        Room room = getRoom(roomId);
        Player blackPlayer = createPlayer(playerName);

        room.join(blackPlayer);
        repository.save(room);

        return room;
    }

    @Override
    public Room makeMove(String roomId, String playerId,                       int fromX, int fromY,
                         int toX, int toY, PieceType promotion) {
        Room room = getRoom(roomId);
        Player player = getPlayer(room, playerId);
        Move move = new Move(
                new Square(fromX, fromY),
                new Square(toX, toY), promotion
        );
        room.makeMove(player, move);
        repository.save(room);

        return room;
    }

    @Override
    public Room getRoom(String roomId) {
        return repository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe ninguna sala con ese id"
                ));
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
        } while (repository.existsById(id));

        return id;
    }
}