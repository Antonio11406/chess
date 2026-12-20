package ulpgc.chess.backend;

import ulpgc.chess.backend.application.RoomService;
import ulpgc.chess.backend.domain.Room;
import ulpgc.chess.backend.infrastructure.FenMapper;
import ulpgc.chess.backend.infrastructure.SQLiteRoomRepository;
import ulpgc.chess.backend.ports.input.RoomUseCase;
import ulpgc.chess.backend.ports.output.RoomRepository;

public class Main {

    public static void main(String[] args) {

        RoomRepository repository =
                new SQLiteRoomRepository("chess.db");

        RoomUseCase service = new RoomService(repository);

        Room room = service.createRoom("Antonio");

        System.out.println("Sala creada: " + room.getId());

        service.joinRoom(room.getId(), "Pedro");

        service.makeMove(
                room.getId(),
                room.getWhitePlayer().id(),
                1, 4, 3, 4
        );

        Room recovered = service.getRoom(room.getId());

        System.out.println("Blancas: " +
                recovered.getWhitePlayer().name());

        System.out.println("Negras: " +
                recovered.getBlackPlayer().name());

        System.out.println("Estado: " +
                recovered.getStatus());

        System.out.println("Movimientos: " +
                recovered.getMoves());

        System.out.println("FEN: " +
                FenMapper.toFen(recovered.getBoard()));
    }
}