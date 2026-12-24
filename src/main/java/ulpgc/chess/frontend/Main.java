package ulpgc.chess.frontend;

import ulpgc.chess.frontend.dto.*;
import ulpgc.chess.frontend.infrastructure.HttpChessService;
import ulpgc.chess.frontend.ports.ChessService;

public class Main {

    public static void main(String[] args) throws Exception {

        ChessService service =
                new HttpChessService("http://localhost:7070");

        RoomSession white = service.createRoom("Antonio");

        System.out.println("Sala creada:");
        System.out.println(white);

        RoomSession black = service.joinRoom(
                white.roomId(), "Pedro"
        );

        System.out.println("Jugador unido:");
        System.out.println(black);

        MoveResponse move = service.sendMove(
                white.roomId(),
                white.playerId(),
                1, 4, 3, 4
        );

        System.out.println("Movimiento realizado:");
        System.out.println(move);

        RoomState state = service.getRoom(white.roomId());

        System.out.println("Estado de la sala:");
        System.out.println(state);
    }
}