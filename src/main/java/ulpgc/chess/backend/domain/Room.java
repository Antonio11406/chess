package ulpgc.chess.backend.domain;

public class Room {
    private final String id;
    private final String whitePlayer;
    private String blackPlayer;
    private Board board;

    public Room(String id, String whitePlayer) {
        this.id = id;
        this.whitePlayer = whitePlayer;
        this.board = new Board();
    }

    public String getId() { return id; }
    public String getWhitePlayer() { return whitePlayer; }
    public String getBlackPlayer() { return blackPlayer; }
    public void setBlackPlayer(String blackPlayer) { this.blackPlayer = blackPlayer; }
    public Board getBoard() { return board; }
    public void setBoard(Board board) { this.board = board; }
}
}
