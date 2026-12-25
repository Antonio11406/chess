package ulpgc.chess.backend.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import ulpgc.chess.backend.domain.Color;
import ulpgc.chess.backend.domain.Move;
import ulpgc.chess.backend.domain.PieceType;
import ulpgc.chess.backend.domain.Room;
import ulpgc.chess.backend.ports.input.RoomUseCase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        registerExceptions(app);
    }

    private void getHistory(Context ctx) {
        String id = ctx.pathParam("id");
        sendResponse(ctx, 200, service.getRoom(id).getMoves());
    }

    private void getRoom(Context ctx) {
        String id = ctx.pathParam("id");
        Room room = service.getRoom(id);
        Map<String, Object> response = new HashMap<>();
        response.put("roomId", room.getId());
        response.put("whitePlayer", room.getWhitePlayer().name());
        if (room.getBlackPlayer() != null) {
            response.put("blackPlayer", room.getBlackPlayer().name());
        }
        response.put("status", room.getStatus());
        response.put("fen", FenMapper.toFen(room.getBoard()));
        response.put("turn", room.getBoard().getCurrentTurn());
        response.put("createdAt", room.getCreatedAt().toString());
        List<Move> moves = room.getMoves();
        if (!moves.isEmpty()) {
            response.put("lastMove", moves.getLast());
        }
        sendResponse(ctx, 200, response);
    }

    private void sendResponse(Context ctx, int num, Object response) {
        ctx.status(num).contentType("application/json").result(gson.toJson(response));
    }

    private void makeMove(Context ctx) {
        String id = ctx.pathParam("id");
        JsonObject body = getBody(ctx);
        String playerId = body.get("playerId").getAsString();
        int fromX = body.get("fromX").getAsInt();
        int fromY = body.get("fromY").getAsInt();
        int toX = body.get("toX").getAsInt();
        int toY = body.get("toY").getAsInt();
        PieceType promotion = null;
        if (body.has("promotion") &&
                !body.get("promotion").isJsonNull()) {
            promotion = PieceType.valueOf(
                    body.get("promotion").getAsString().toUpperCase()
            );
        }
        Room room =service.makeMove(id, playerId, fromX, fromY, toX, toY, promotion);
        Map<String, Object> response = new HashMap<>();
        response.put("status", room.getStatus());
        response.put("fen", FenMapper.toFen(room.getBoard()));
        response.put("turn", room.getBoard().getCurrentTurn());

        sendResponse(ctx, 200, response);
    }

    private void joinRoom(Context ctx) {
        String id = ctx.pathParam("id");
        JsonObject body = getBody(ctx);
        String playerName = body.get("playerName").getAsString();
        Room room = service.joinRoom(id, playerName);
        Map<String, Object> response = new HashMap<>();
        response.put("roomId", room.getId());
        response.put("playerId", room.getBlackPlayer().id());
        response.put("color", Color.black);
        response.put("status", room.getStatus());
        sendResponse(ctx, 200, response);

    }

    private JsonObject getBody(Context ctx) {
        try {
            JsonObject body = gson.fromJson(
                    ctx.body(), JsonObject.class
            );
            if (body == null) {
                throw new IllegalArgumentException(
                        "El cuerpo de la petición está vacío"
                );
            }
            return body;
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("JSON inválido");
        }
    }

    private void createRoom(Context ctx) {
        JsonObject body = getBody(ctx);
        String playerName = body.get("playerName").getAsString();
        Room room = service.createRoom(playerName);
        Map<String, Object> response = new HashMap<>();
        response.put("roomId", room.getId());
        response.put("playerId", room.getWhitePlayer().id());
        response.put("color", Color.white);
        response.put("status", room.getStatus());
        sendResponse(ctx, 201, response);
    }

    private void registerExceptions(Javalin app) {

        app.exception(IllegalArgumentException.class, (e, ctx) -> {
            sendResponse(ctx, 400, Map.of(
                    "error", e.getMessage()
            ));
        });
        app.exception(IllegalStateException.class, (e, ctx) -> {
            sendResponse(ctx, 409, Map.of(
                    "error", e.getMessage()
            ));
        });
    }
}
