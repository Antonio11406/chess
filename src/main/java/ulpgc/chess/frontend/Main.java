package ulpgc.chess.frontend;

import ulpgc.chess.frontend.application.ChessController;
import ulpgc.chess.frontend.application.RoomController;
import ulpgc.chess.frontend.dto.RoomSession;
import ulpgc.chess.frontend.infrastructure.HttpChessService;
import ulpgc.chess.frontend.ports.ChessService;
import ulpgc.chess.frontend.swing.ChessWindow;
import ulpgc.chess.frontend.swing.RoomWindow;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Main {

    public static void main(String[] args) {

        ChessService service =
                new HttpChessService("http://localhost:7070");

        SwingUtilities.invokeLater(() ->
                openRoomWindow(service)
        );
    }

    private static void openRoomWindow(ChessService service) {

        RoomWindow window = new RoomWindow(
                session -> openChessWindow(service, session)
        );

        RoomController controller = new RoomController(
                window,
                service,
                SwingUtilities::invokeLater
        );

        window.setController(controller);

        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                controller.stop();
            }
        });

        window.setVisible(true);
    }

    private static void openChessWindow(
            ChessService service, RoomSession session) {

        ChessWindow window = new ChessWindow(session.color());

        window.setTitle(
                "Cono Chess | Sala: " + session.roomId()
                        + " | Color: " + session.color()
        );

        ChessController controller = new ChessController(
                window,
                service,
                session,
                SwingUtilities::invokeLater
        );

        window.setSquareClickListener(controller);
        window.setHistoryListeners(
                controller::showHistory,
                controller::previousMove,
                controller::nextMove,
                controller::returnToLive
        );

        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.stop();
            }
        });

        window.setVisible(true);

        controller.start();
    }
}