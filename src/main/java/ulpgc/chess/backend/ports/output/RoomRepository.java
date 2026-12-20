package ulpgc.chess.backend.ports.output;

import ulpgc.chess.backend.domain.Room;

import java.util.Optional;

public interface RoomRepository {

    void save(Room room);

    Optional<Room> findById(String id);

    boolean existsById(String id);

}
