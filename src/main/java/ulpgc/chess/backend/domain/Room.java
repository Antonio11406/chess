package ulpgc.chess.backend.domain;

import jdk.jshell.Snippet;

import java.time.LocalDateTime;
import java.util.List;

public class Room {
    private final String id;
    private final Player whitePlayer;
    private Player blackPlayer;
    private Board board;
    private GameStatus status;
    private final LocalDateTime createdAt;
    private final List<Move> moves;

    public Room(String id, Player whitePlayer, LocalDateTime createdAt, List<Move> moves) {
        this.id = id;
        this.whitePlayer = whitePlayer;
        this.createdAt = createdAt;
        this.moves = moves;
    }

    public void join(Player player){
        if (isFull()) {
            throw new IllegalStateException("La sala está llena");
        }

        if (whitePlayer.id().equals(player.id())) {
            throw new IllegalArgumentException(
                    "El jugador ya pertenece a la sala"
            );
        }

        this.blackPlayer = player;
        this.status = GameStatus.PLAYING;
    }

    public void makeMove(Player player, Move move){
        if (!isFull()) {
            throw new IllegalStateException(
                    "Falta el segundo jugador"
            );
        }

        if (isFinished()) {
            throw new IllegalStateException(
                    "La partida ha terminado"
            );
        }

        if (!getCurrentPlayer().id().equals(player.id())) {
            throw new IllegalArgumentException(
                    "No es tu turno"
            );
        }

        try {
            board = board.move(move);

            if (board.isStalemate()) {
                status = GameStatus.STALEMATE;
            }

        } catch (CheckmateException e) {
            board = e.getFinalBoard();
            status = GameStatus.CHECKMATE;
        }

        moves.add(move);
    }

    public boolean isFull(){
        return blackPlayer != null;
    }

    public boolean isFinished(){
        return status == GameStatus.CHECKMATE ||
                status == GameStatus.STALEMATE;
    }

    public Player getCurrentPlayer(){
        return board.getCurrentTurn() == Color.white
                ? whitePlayer
                : blackPlayer;
    }

    public Player getWhitePlayer() {
        return whitePlayer;
    }

    public Player getBlackPlayer() {
        return blackPlayer;
    }
}
