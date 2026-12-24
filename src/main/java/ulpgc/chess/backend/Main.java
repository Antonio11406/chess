package ulpgc.chess.backend;

import io.javalin.Javalin;
import ulpgc.chess.backend.application.RoomService;
import ulpgc.chess.backend.infrastructure.RoomController;
import ulpgc.chess.backend.infrastructure.SQLiteRoomRepository;
import ulpgc.chess.backend.ports.input.RoomUseCase;
import ulpgc.chess.backend.ports.output.RoomRepository;

public class Main {

    public static void main(String[] args) {

        RoomRepository repository =
                new SQLiteRoomRepository("chess.db");

        RoomUseCase service =
                new RoomService(repository);

        RoomController controller =
                new RoomController(service);

        Javalin app = Javalin.create();

        controller.registerRoutes(app);

        app.start(7070);
    }
}