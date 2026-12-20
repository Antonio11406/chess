package ulpgc.chess.frontend.ports;

public interface ChessService {
    String createRoom(String player) throws Exception;
    void joinRoom(String roomId, String player) throws Exception;
    String sendMove(String roomId, int fromX, int fromY, int toX, int toY) throws Exception;
}
