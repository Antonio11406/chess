package ulpgc.chess.frontend.application;

import ulpgc.chess.frontend.dto.RoomSession;
import ulpgc.chess.frontend.ports.ChessService;
import ulpgc.chess.frontend.ports.RoomView;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RoomController {

    private final RoomView view;
    private final ChessService service;
    private final Executor ui;

    private final ExecutorService worker =
            Executors.newSingleThreadExecutor();

    public RoomController(RoomView view,
                          ChessService service,
                          Executor ui) {
        this.view = view;
        this.service = service;
        this.ui = ui;
    }

    public void createRoom(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            view.showError("Introduce un nombre");
            return;
        }

        view.showLoading(true);

        worker.execute(() -> {
            try {
                RoomSession session =
                        service.createRoom(playerName.trim());

                ui.execute(() -> {
                    view.showLoading(false);
                    view.openGame(session);
                });

            } catch (Exception e) {
                ui.execute(() -> {
                    view.showLoading(false);
                    view.showError(e.getMessage());
                });
            }
        });
    }

    public void joinRoom(String roomId, String playerName) {

        if (playerName == null || playerName.isBlank()) {
            view.showError("Introduce un nombre");
            return;
        }

        if (roomId == null || roomId.isBlank()) {
            view.showError("Introduce el código de la sala");
            return;
        }

        view.showLoading(true);

        worker.execute(() -> {
            try {
                RoomSession session = service.joinRoom(
                        roomId.trim().toUpperCase(),
                        playerName.trim()
                );

                ui.execute(() -> {
                    view.showLoading(false);
                    view.openGame(session);
                });

            } catch (Exception e) {
                ui.execute(() -> {
                    view.showLoading(false);
                    view.showError(e.getMessage());
                });
            }
        });
    }

    public void stop() {
        worker.shutdownNow();
    }
}