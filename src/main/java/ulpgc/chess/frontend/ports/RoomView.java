package ulpgc.chess.frontend.ports;

import ulpgc.chess.frontend.dto.RoomSession;

public interface RoomView {
    void showError(String message);
    void showLoading(boolean loading);
    void openGame(RoomSession session);
}
