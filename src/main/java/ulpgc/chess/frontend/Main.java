package ulpgc.chess.frontend;

import ulpgc.chess.frontend.application.ChessController;
import ulpgc.chess.frontend.dto.RoomSession;
import ulpgc.chess.frontend.infrastructure.HttpChessService;
import ulpgc.chess.frontend.ports.ChessService;
import ulpgc.chess.frontend.swing.ChessWindow;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Main {

    public static void main(String[] args) {

        ChessService service =
                new HttpChessService("http://localhost:7070");

        SwingUtilities.invokeLater(() -> startGame(service));
    }

    private static void startGame(ChessService service) {

        String playerName = JOptionPane.showInputDialog(
                "Introduce tu nombre"
        );

        if (playerName == null || playerName.isBlank()) return;

        String[] options = {"Crear sala", "Unirse a sala"};

        int option = JOptionPane.showOptionDialog(
                null,
                "¿Qué deseas hacer?",
                "cheCono",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (option == -1) return;

        String roomId = option == 1
                ? JOptionPane.showInputDialog(
                "Introduce el código de la sala"
        )
                : null;

        if (option == 1 &&
                (roomId == null || roomId.isBlank())) return;

        new SwingWorker<RoomSession, Void>() {

            @Override
            protected RoomSession doInBackground()
                    throws Exception {

                if (option == 0) {
                    return service.createRoom(playerName.trim());
                }

                return service.joinRoom(
                        roomId.trim().toUpperCase(),
                        playerName.trim()
                );
            }

            @Override
            protected void done() {
                try {
                    RoomSession session = get();
                    openChessWindow(service, session);

                } catch (Exception e) {
                    Throwable cause = e.getCause() != null
                            ? e.getCause()
                            : e;

                    JOptionPane.showMessageDialog(
                            null,
                            cause.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    private static void openChessWindow(
            ChessService service, RoomSession session) {

        ChessWindow window = new ChessWindow();

        window.setTitle(
                "cheCono | Sala: " + session.roomId()
                        + " | Color: " + session.color()
        );

        ChessController controller = new ChessController(
                window,
                service,
                session,
                SwingUtilities::invokeLater
        );

        window.setSquareClickListener(controller);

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