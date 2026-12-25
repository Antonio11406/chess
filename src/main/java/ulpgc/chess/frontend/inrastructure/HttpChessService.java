package ulpgc.chess.frontend.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import ulpgc.chess.backend.domain.Move;
import ulpgc.chess.backend.domain.PieceType;
import ulpgc.chess.frontend.dto.*;
import ulpgc.chess.frontend.ports.ChessService;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HttpChessService implements ChessService {

    private final String url;
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public HttpChessService(String url) {
        this.url = url;
    }

    private String post(String endpoint, Object body)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + endpoint))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        gson.toJson(body)
                ))
                .build();

        return sendRequest(request);
    }

    private String get(String endpoint)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + endpoint))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        return sendRequest(request);
    }

    private String sendRequest(HttpRequest request)
            throws IOException, InterruptedException {

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() >= 400) {
            String message = "Error HTTP " + response.statusCode();
            try {
                JsonObject error = gson.fromJson(
                        response.body(), JsonObject.class
                );
                if (error != null && error.has("error")) {
                    message = error.get("error").getAsString();
                }
            } catch (com.google.gson.JsonParseException e) {
            }
            throw new IOException(message);
        }

        return response.body();
    }

    @Override
    public RoomSession createRoom(String playerName) throws Exception {
        Map<String, String> body = Map.of(
                "playerName", playerName
        );

        String response = post("/rooms", body);

        return gson.fromJson(response, RoomSession.class);
    }

    @Override
    public RoomSession joinRoom(String roomId, String playerName) throws Exception {
        Map<String, String> body = Map.of(
                "playerName", playerName
        );
        String response = post(
                "/rooms/" + roomId + "/join", body
        );
        return gson.fromJson(response, RoomSession.class);
    }

    @Override
    public RoomState getRoom(String roomId) throws Exception {
        String response = get("/rooms/" + roomId);
        return gson.fromJson(response, RoomState.class);
    }

    @Override
    public MoveResponse sendMove(String roomId, String playerId, int fromX, int fromY, int toX, int toY, PieceType promotion) throws Exception {
        Map<String, Object> body = new HashMap<>();

        body.put("playerId", playerId);
        body.put("fromX", fromX);
        body.put("fromY", fromY);
        body.put("toX", toX);
        body.put("toY", toY);

        if (promotion != null) {
            body.put("promotion", promotion.name());
        }

        String response = post(
                "/rooms/" + roomId + "/move", body
        );

        return gson.fromJson(response, MoveResponse.class);
    }

    @Override
    public List<Move> getHistory(String roomId)
            throws IOException, InterruptedException {

        String response = get(
                "/rooms/" + roomId + "/history"
        );

        return gson.fromJson(
                response,
                new TypeToken<List<Move>>() {}.getType()
        );
    }
}