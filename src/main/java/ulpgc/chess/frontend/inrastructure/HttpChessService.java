//package ulpgc.chess.frontend.inrastructure;
//
//import com.google.gson.Gson;
//import ulpgc.chess.frontend.ports.ChessService;
//
//import java.net.http.HttpClient;
//import java.util.Map;
//
//import static io.javalin.apibuilder.ApiBuilder.post;
//
//public class HttpChessService implements ChessService {
//    private final String url;
//    private final HttpClient client = HttpClient.newHttpClient();
//    private final Gson gson = new Gson();
//
//    public HttpChessService(String url){
//        this.url = url;
//    }
//
//    @Override
//    public String createRoom(String player) throws Exception {
//        String res = post("/rooms" , gson.toJson(Map.of("player", player)));
//        Map<String, String> data = gson.fromJson(res, Map.class);
//        return data.get("roomID");
//    }
//
//    @Override
//    public void joinRoom(String roomId, String player) throws Exception {
//
//    }
//
//    @Override
//    public String sendMove(String roomId, int fromX, int fromY, int toX, int toY) throws Exception {
//        return "";
//    }
//}
