package ulpgc.chess.backend.infrastructure;

import ulpgc.chess.backend.domain.Room;
import ulpgc.chess.backend.ports.output.RoomRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryRoomRepository implements RoomRepository {
    Map<String, Room> rooms = new HashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.getId(), room);
    }


    @Override
    public Optional<Room> findById(String id) {
        return Optional.ofNullable(rooms.get(id));
    }

    @Override
    public boolean existsById(String id) {
        return rooms.containsKey(id);
    }
}
