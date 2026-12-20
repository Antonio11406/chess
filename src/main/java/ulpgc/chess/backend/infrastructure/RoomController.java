package ulpgc.chess.backend.infrastructure;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;
import ulpgc.chess.backend.ports.input.RoomUseCase;

public class RoomController {
    private final RoomUseCase service;
    private final Gson gson = new Gson();

    public RoomController(RoomUseCase service) {
        this.service = service;
    }

    public void registerRoutes(Javalin app){
        app.post("/rooms", this::createRoom);
        app.post("/rooms/{id}/join", this::joinRoom);
        app.post("/rooms/{id}/move", this::makeMove);
        app.get("/rooms/{id}", this::getRoom);
        app.get("/rooms/{id}/history", this::getHistory);
    }

    private void getHistory(Context context) {

    }

    private void getRoom(Context context) {

    }

    private void makeMove(Context context) {

    }

    private void joinRoom(Context context) {

    }

    private void createRoom(Context context) {

    }
}
