package ulpgc.chess.backend;

import com.google.gson.Gson;
import io.javalin.Javalin;
import ulpgc.chess.backend.aplication.RoomService;
import ulpgc.chess.backend.domain.CheckmateException;
import ulpgc.chess.backend.domain.Room;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        RoomService service = new RoomService();
        Gson gson = new Gson();
        Javalin app = Javalin.create().start(7070);

        app.post("/rooms", ctx -> {
            Map<String, String> body = gson.fromJson(ctx.body(), Map.class);
            Room room = service.createRoom(body.get("player"));
            ctx.status(201).result(gson.toJson(Map.of("roomId", room.getId(), "status", "WAITING")));
        });

        app.post("/rooms/{id}/join", ctx -> {
            Map<String, String> body = gson.fromJson(ctx.body(), Map.class);
            Room room = service.joinRoom(ctx.pathParam("id"), body.get("player"));
            ctx.result(gson.toJson(Map.of("roomId", room.getId(), "status", "PLAYING")));
        });

        app.post("/rooms/{id}/move", ctx -> {
            Map<String, Double> body = gson.fromJson(ctx.body(), Map.class);
            service.makeMove(
                    ctx.pathParam("id"),
                    body.get("fromX").intValue(), body.get("fromY").intValue(),
                    body.get("toX").intValue(), body.get("toY").intValue()
            );
            ctx.result(gson.toJson(Map.of("status", "OK")));
        });

        app.exception(CheckmateException.class, (e, ctx) ->
                ctx.status(200).result(gson.toJson(Map.of("status", "CHECKMATE", "message", e.getMessage()))));
        app.exception(IllegalArgumentException.class, (e, ctx) ->
                ctx.status(400).result(gson.toJson(Map.of("error", e.getMessage()))));
    }
}
